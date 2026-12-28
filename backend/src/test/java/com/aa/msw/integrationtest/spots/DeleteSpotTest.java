package com.aa.msw.integrationtest.spots;

import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserToSpotDao;
import com.aa.msw.gen.api.EditPrivateSpotRequest;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.aa.msw.model.Spot;
import com.google.gson.Gson;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DeleteSpotTest extends IntegrationTest {

    @Autowired
    private SpotDao spotDao;
    @Autowired
    private UserToSpotDao userToSpotDao;

    @Test
    public void shouldDeletePrivateSpotOfUser() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);

        deleteSpot(TestUser.ALICE, spotId);

        assertTrue(spotDao.find(spotId).isEmpty());
        assertTrue(userToSpotDao.getUserToSpots(spotId).isEmpty());
    }

    @Test
    public void shouldOnlyRemovePublicSpotFromUser() {
        registerUser(TestUser.ALICE);
        registerUser(TestUser.BOB);
        SpotId publicSpotId = spotDao.getPublicSpots().stream()
                .map(Spot::spotId)
                .filter(spotId -> userToSpotDao.getUserToSpots(spotId).size() >= 2)
                .findFirst()
                .orElseThrow();
        int numberOfUsersBefore = userToSpotDao.getUserToSpots(publicSpotId).size();

        deleteSpot(TestUser.ALICE, publicSpotId);

        assertTrue(spotDao.find(publicSpotId).isPresent());
        assertEquals(numberOfUsersBefore - 1, userToSpotDao.getUserToSpots(publicSpotId).size());
    }

    @Test
    public void shouldNotTouchPrivateSpotOfOtherUser() {
        SpotId spotIdOfAlice = addPrivateSpot(TestUser.ALICE);

        deleteSpot(TestUser.BOB, spotIdOfAlice);

        assertTrue(spotDao.find(spotIdOfAlice).isPresent());
        assertEquals(1, userToSpotDao.getUserToSpots(spotIdOfAlice).size());
    }

    @Test
    public void shouldIgnoreEditOfDeletedSpot() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);
        deleteSpot(TestUser.ALICE, spotId);

        editSpot(TestUser.ALICE, spotId, "newName");

        assertTrue(spotDao.find(spotId).isEmpty());
    }

    @Test
    public void shouldStillBeAbleToEditPrivateSpot() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);

        editSpot(TestUser.ALICE, spotId, "newName");

        assertEquals("newName", spotDao.get(spotId).name());
    }

    private void editSpot(TestUser user, SpotId spotId, String newName) {
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(new EditPrivateSpotRequest(createApiSpot(spotId.getId(), newName))))
                .patch("/api/v1/spot/" + spotId.getId())
                .then()
                .statusCode(HttpStatus.OK.value());
    }

    private void deleteSpot(TestUser user, SpotId spotId) {
        getTemplateRequest(user)
                .delete("/api/v1/spot/" + spotId.getId())
                .then()
                .statusCode(HttpStatus.OK.value());
    }
}
