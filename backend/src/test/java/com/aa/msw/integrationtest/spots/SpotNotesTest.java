package com.aa.msw.integrationtest.spots;

import com.aa.msw.database.helpers.UserToSpot;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.database.repository.dao.UserToSpotDao;
import com.aa.msw.gen.api.EditPrivateSpotRequest;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.google.gson.Gson;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SpotNotesTest extends IntegrationTest {

    @Autowired
    private SpotDao spotDao;
    @Autowired
    private UserToSpotDao userToSpotDao;

    @Test
    public void shouldSaveNotesOfPrivateSpot() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);
        assertEquals(200, updateNotes(TestUser.ALICE, spotId, "parking"));
        assertEquals("parking", onlyMapping(spotId).notes());
    }

    @Test
    public void shouldNotChangeNotesOfOtherUser() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);
        updateNotes(TestUser.BOB, spotId, "bob was here");
        assertNull(onlyMapping(spotId).notes());
    }

    @Test
    public void shouldKeepNotesWhenEditingPublicSpot() {
        registerUser(TestUser.CAROL);
        SpotId publicSpotId = spotDao.getPublicSpots().iterator().next().spotId();
        assertEquals(200, updateNotes(TestUser.CAROL, publicSpotId, "tips"));

        int status = getTemplateRequest(TestUser.CAROL)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(new EditPrivateSpotRequest(createApiSpot(publicSpotId.getId(), "copyOfPublicSpot"))))
                .patch("/api/v1/spot/" + publicSpotId.getId()).statusCode();
        assertEquals(200, status);

        String spots = getTemplateRequest(TestUser.CAROL).get("/api/v1/spots").asString();
        assertTrue(spots.contains("copyOfPublicSpot"), "copy exists");
        assertTrue(spots.contains("tips"), "notes survive the copy");
    }

    @Test
    public void shouldExportNotes() {
        SpotId spotId = addPrivateSpot(TestUser.ALICE);
        updateNotes(TestUser.ALICE, spotId, "exportedNote");

        String export = getTemplateRequest(TestUser.ALICE).get("/api/v1/user/export").asString();

        assertTrue(export.contains("exportedNote"));
    }

    private UserToSpot onlyMapping(SpotId spotId) {
        return userToSpotDao.getUserToSpots(spotId).iterator().next();
    }

    private int updateNotes(TestUser user, SpotId spotId, String notes) {
        return getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(Map.of("notes", notes)))
                .patch("/api/v1/spot/" + spotId.getId() + "/notes").statusCode();
    }
}
