package com.aa.msw.integrationtest.user;

import com.aa.msw.auth.FirebaseAccountServiceMock;
import com.aa.msw.database.exceptions.NoSuchUserException;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.database.helpers.id.UserId;
import com.aa.msw.database.repository.dao.NotificationDao;
import com.aa.msw.database.repository.dao.SpotCurrentInfoDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserDao;
import com.aa.msw.database.repository.dao.UserToSpotDao;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteUserTest extends IntegrationTest {

    @Autowired
    private UserDao userDao;
    @Autowired
    private SpotDao spotDao;
    @Autowired
    private SpotCurrentInfoDao spotCurrentInfoDao;
    @Autowired
    private UserToSpotDao userToSpotDao;
    @Autowired
    private NotificationDao notificationDao;
    @Autowired
    private FirebaseAccountServiceMock firebaseAccountService;

    private SpotId privateSpotOfAlice;
    private UserId alice;

    @BeforeEach
    public void createDataOfAlice() throws NoSuchUserException {
        privateSpotOfAlice = addPrivateSpot(TestUser.ALICE);
        subscribeToNotifications(TestUser.ALICE);
        alice = userIdOf(TestUser.ALICE);
    }

    @AfterEach
    public void resetFirebase() {
        firebaseAccountService.reset();
    }

    @Test
    public void shouldDeleteAllDataOfUser() {
        int numberOfPublicSpots = spotDao.getPublicSpots().size();

        deleteUser(TestUser.ALICE, HttpStatus.OK);

        assertThrows(NoSuchUserException.class, () -> userIdOf(TestUser.ALICE));
        assertTrue(spotDao.find(privateSpotOfAlice).isEmpty());
        assertNull(spotCurrentInfoDao.get(privateSpotOfAlice));
        assertTrue(userToSpotDao.getAll().stream().noneMatch(userToSpot -> userToSpot.userId().equals(alice)));
        assertTrue(notificationDao.getSubscriptionsForUser(alice).isEmpty());
        assertFalse(firebaseAccountService.accountExists(new UserExtId(TestUser.ALICE.extUserId())));
        assertEquals(numberOfPublicSpots, spotDao.getPublicSpots().size());
    }

    @Test
    public void shouldKeepDataOfOtherUsers() throws NoSuchUserException {
        SpotId privateSpotOfBob = addPrivateSpot(TestUser.BOB);
        subscribeToNotifications(TestUser.BOB);
        UserId bob = userIdOf(TestUser.BOB);
        long numberOfSpotsOfBob = numberOfSpotsOf(bob);

        deleteUser(TestUser.ALICE, HttpStatus.OK);

        assertEquals(bob, userIdOf(TestUser.BOB));
        assertTrue(spotDao.find(privateSpotOfBob).isPresent());
        assertEquals(numberOfSpotsOfBob, numberOfSpotsOf(bob));
        assertEquals(1, notificationDao.getSubscriptionsForUser(bob).size());
    }

    @Test
    public void shouldKeepAllDataIfFirebaseFails() throws NoSuchUserException {
        long numberOfSpotsOfAlice = numberOfSpotsOf(alice);
        firebaseAccountService.setAvailable(false);

        deleteUser(TestUser.ALICE, HttpStatus.SERVICE_UNAVAILABLE);

        assertEquals(alice, userIdOf(TestUser.ALICE));
        assertTrue(spotDao.find(privateSpotOfAlice).isPresent());
        assertEquals(numberOfSpotsOfAlice, numberOfSpotsOf(alice));
        assertEquals(1, notificationDao.getSubscriptionsForUser(alice).size());
    }

    @Test
    public void shouldDeleteUserIfFirebaseAccountIsAlreadyGone() {
        firebaseAccountService.removeAccount(TestUser.ALICE.extUserId());

        deleteUser(TestUser.ALICE, HttpStatus.OK);

        assertThrows(NoSuchUserException.class, () -> userIdOf(TestUser.ALICE));
    }

    @Test
    public void shouldRejectStillValidTokenAfterDeletion() {
        deleteUser(TestUser.ALICE, HttpStatus.OK);

        getTemplateRequest(TestUser.ALICE)
                .post("/api/v1/user/register")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

        assertThrows(NoSuchUserException.class, () -> userIdOf(TestUser.ALICE));
    }

    @Test
    public void shouldBeAbleToRegisterAgainWithNewFirebaseAccount() throws NoSuchUserException {
        deleteUser(TestUser.ALICE, HttpStatus.OK);
        firebaseAccountService.reset();

        registerUser(TestUser.ALICE);

        assertNotEquals(alice, userIdOf(TestUser.ALICE));
    }

    private void deleteUser(TestUser user, HttpStatus expectedStatus) {
        getTemplateRequest(user)
                .delete("/api/v1/user")
                .then()
                .statusCode(expectedStatus.value());
    }

    private void subscribeToNotifications(TestUser user) {
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body("{\"token\": \"pushTokenOf" + user.extUserId() + "\"}")
                .post("/api/v1/notifications/register")
                .then()
                .statusCode(HttpStatus.OK.value());
    }

    private UserId userIdOf(TestUser user) throws NoSuchUserException {
        return userDao.getUser(new UserExtId(user.extUserId())).userId();
    }

    private long numberOfSpotsOf(UserId userId) {
        return userToSpotDao.getAll().stream()
                .filter(userToSpot -> userToSpot.userId().equals(userId))
                .count();
    }
}
