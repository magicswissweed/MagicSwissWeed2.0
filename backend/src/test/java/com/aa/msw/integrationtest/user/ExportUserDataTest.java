package com.aa.msw.integrationtest.user;

import com.aa.msw.auth.FirebaseAccountServiceMock;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.gen.api.AddPrivateSpotRequest;
import com.aa.msw.gen.api.ApiSpot;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.google.gson.Gson;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.aa.msw.integrationtest.TestUser.ALICE;
import static com.aa.msw.integrationtest.TestUser.BOB;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExportUserDataTest extends IntegrationTest {

    private static final String SPOT_OF_ALICE = "spotOfAlice";
    private static final String SPOT_OF_BOB = "spotOfBob";

    @Autowired
    private SpotDao spotDao;
    @Autowired
    private FirebaseAccountServiceMock firebaseAccountService;

    @BeforeEach
    public void registerUsersWithoutPrivateData() {
        for (TestUser user : List.of(ALICE, BOB)) {
            firebaseAccountService.reset();
            getTemplateRequest(user).delete("/api/v1/user").then().statusCode(HttpStatus.OK.value());
            firebaseAccountService.reset();
            registerUser(user);
        }
    }

    @AfterEach
    public void resetFirebase() {
        firebaseAccountService.reset();
    }

    @Test
    public void shouldExportAccountAndFirebaseAccount() {
        JsonPath export = exportDataOf(ALICE);

        assertNotNull(OffsetDateTime.parse(export.getString("exportedAt")));
        assertEquals(Map.of("firebaseId", ALICE.extUserId(), "email", ALICE.email()), export.getMap("account"));
        assertEquals("firebaseEmailOf" + ALICE.extUserId(), export.getString("firebaseAccount.email"));
        assertTrue(export.getBoolean("firebaseAccount.emailVerified"));
        assertEquals("nameOf" + ALICE.extUserId(), export.getString("firebaseAccount.name"));
        assertEquals("photoUrlOf" + ALICE.extUserId(), export.getString("firebaseAccount.photoUrl"));
        assertEquals(List.of("password", "google.com"), export.getList("firebaseAccount.loginMethods"));
        assertEquals(FirebaseAccountServiceMock.CREATED_AT, OffsetDateTime.parse(export.getString("firebaseAccount.createdAt")));
        assertEquals(FirebaseAccountServiceMock.LAST_LOGIN_AT, OffsetDateTime.parse(export.getString("firebaseAccount.lastLoginAt")));
    }

    @Test
    public void shouldExportPrivateAndPublicSpots() {
        addPrivateSpotWithNotification(ALICE, SPOT_OF_ALICE);

        List<Map<String, Object>> spots = exportDataOf(ALICE).getList("spots");

        Map<String, Object> privateSpot = spots.stream().filter(spot -> SPOT_OF_ALICE.equals(spot.get("name"))).findFirst().orElseThrow();
        assertEquals("RIVER_SURF", privateSpot.get("spotType"));
        assertEquals(Map.of("country", "CH", "externalId", "2018"), privateSpot.get("station"));
        assertEquals("FLOW", privateSpot.get("measurementType"));
        assertEquals(20.0, ((Number) privateSpot.get("minValue")).doubleValue());
        assertEquals(30.0, ((Number) privateSpot.get("maxValue")).doubleValue());
        assertEquals(false, privateSpot.get("isPublic"));
        assertEquals(0, privateSpot.get("position"));
        assertEquals(true, privateSpot.get("withNotification"));

        List<Map<String, Object>> publicSpots = spots.stream().filter(spot -> spot.get("isPublic").equals(true)).toList();
        assertFalse(publicSpots.isEmpty());
        assertEquals(spotDao.getPublicSpots().size(), publicSpots.size());
        assertTrue(publicSpots.stream().allMatch(spot -> spot.get("withNotification").equals(false)));
        assertTrue(publicSpots.stream().allMatch(spot -> spot.get("position") instanceof Integer));
    }

    @Test
    public void shouldExportAllPushTokens() {
        subscribeToNotifications(ALICE, "phoneOfAlice");
        subscribeToNotifications(ALICE, "laptopOfAlice");

        assertEquals(
                Set.of("phoneOfAlice", "laptopOfAlice"),
                Set.copyOf(exportDataOf(ALICE).getList("pushTokens")));
    }

    @Test
    public void shouldNotExportDataOfOtherUsers() {
        addPrivateSpotWithNotification(ALICE, SPOT_OF_ALICE);
        addPrivateSpotWithNotification(BOB, SPOT_OF_BOB);
        subscribeToNotifications(ALICE, "phoneOfAlice");
        subscribeToNotifications(BOB, "phoneOfBob");

        JsonPath export = exportDataOf(ALICE);

        assertTrue(export.getList("spots.name").contains(SPOT_OF_ALICE));
        assertFalse(export.getList("spots.name").contains(SPOT_OF_BOB));
        assertEquals(List.of("phoneOfAlice"), export.getList("pushTokens"));
    }

    @Test
    public void shouldExportUserWithoutPrivateSpotsAndPushTokens() {
        JsonPath export = exportDataOf(ALICE);

        assertEquals(spotDao.getPublicSpots().size(), export.getList("spots").size());
        assertTrue(export.getList("pushTokens").isEmpty());
    }

    @Test
    public void shouldNotExportAnythingIfFirebaseIsUnavailable() {
        firebaseAccountService.setAvailable(false);

        getTemplateRequest(ALICE)
                .get("/api/v1/user/export")
                .then()
                .statusCode(HttpStatus.SERVICE_UNAVAILABLE.value())
                .body(emptyString());
    }

    @Test
    public void shouldExportWithoutFirebaseAccountIfItIsGone() {
        firebaseAccountService.removeAccount(ALICE.extUserId());

        JsonPath export = exportDataOf(ALICE);

        assertNull(export.get("firebaseAccount"));
        assertEquals(ALICE.extUserId(), export.getString("account.firebaseId"));
    }

    private JsonPath exportDataOf(TestUser user) {
        return getTemplateRequest(user)
                .get("/api/v1/user/export")
                .then()
                .statusCode(HttpStatus.OK.value())
                .header(HttpHeaders.CACHE_CONTROL, containsString("no-store"))
                .extract()
                .jsonPath();
    }

    private void addPrivateSpotWithNotification(TestUser user, String name) {
        ApiSpot spot = createApiSpot(UUID.randomUUID(), name).withNotification(true);
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(new AddPrivateSpotRequest(spot, 0)))
                .post("/api/v1/spot")
                .then()
                .statusCode(HttpStatus.OK.value());
    }

    private void subscribeToNotifications(TestUser user, String token) {
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(Map.of("token", token))
                .post("/api/v1/notifications/register")
                .then()
                .statusCode(HttpStatus.OK.value());
    }
}
