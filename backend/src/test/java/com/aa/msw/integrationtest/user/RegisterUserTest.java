package com.aa.msw.integrationtest.user;

import com.aa.msw.auth.FirebaseAccountServiceMock;
import com.aa.msw.database.exceptions.NoSuchUserException;
import com.aa.msw.database.helpers.id.UserExtId;
import com.aa.msw.database.repository.dao.UserDao;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RegisterUserTest extends IntegrationTest {

    private static final UserExtId EXT_ID_OF_CAROL = new UserExtId(TestUser.CAROL.extUserId());

    @Autowired
    private UserDao userDao;
    @Autowired
    private FirebaseAccountServiceMock firebaseAccountService;

    @AfterEach
    public void cleanUp() throws NoSuchUserException {
        firebaseAccountService.reset();
        registerUser(TestUser.CAROL);
        userDao.delete(userDao.getUser(EXT_ID_OF_CAROL));
    }

    @Test
    public void shouldRegisterUnknownUserWithFirebaseAccount() {
        registerUser(TestUser.CAROL);

        assertDoesNotThrow(() -> userDao.getUser(EXT_ID_OF_CAROL));
    }

    @Test
    public void shouldRejectUnknownUserWithoutFirebaseAccount() {
        firebaseAccountService.removeAccount(TestUser.CAROL.extUserId());

        assertRequestFailsWithoutCreatingUser(HttpStatus.UNAUTHORIZED);
    }

    @Test
    public void shouldNotRegisterUnknownUserIfFirebaseIsUnavailable() {
        firebaseAccountService.setAvailable(false);

        assertRequestFailsWithoutCreatingUser(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    public void shouldNotAskFirebaseForKnownUser() {
        registerUser(TestUser.CAROL);
        firebaseAccountService.setAvailable(false);

        registerUser(TestUser.CAROL);
    }

    @Test
    public void shouldRegisterUserOnceForParallelRequests() {
        firebaseAccountService.setNumberOfParallelChecks(2);

        CompletableFuture.allOf(
                CompletableFuture.runAsync(() -> registerUser(TestUser.CAROL)),
                CompletableFuture.runAsync(() -> registerUser(TestUser.CAROL))
        ).join();

        long numberOfUsers = userDao.getAll().stream()
                .filter(user -> user.externalId().equals(EXT_ID_OF_CAROL))
                .count();
        assertEquals(1, numberOfUsers);
    }

    private void assertRequestFailsWithoutCreatingUser(HttpStatus expectedStatus) {
        getTemplateRequest(TestUser.CAROL)
                .get("/api/v1/spots")
                .then()
                .statusCode(expectedStatus.value());
        assertThrows(NoSuchUserException.class, () -> userDao.getUser(EXT_ID_OF_CAROL));
    }
}
