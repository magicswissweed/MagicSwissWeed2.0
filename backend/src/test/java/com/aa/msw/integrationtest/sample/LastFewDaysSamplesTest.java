package com.aa.msw.integrationtest.sample;

import com.aa.msw.database.helpers.id.SampleId;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.repository.dao.SampleDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.gen.api.AddPrivateSpotRequest;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiSpot;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.aa.msw.model.Sample;
import com.aa.msw.model.Spot;
import com.google.gson.Gson;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public class LastFewDaysSamplesTest extends IntegrationTest {

    private static final float VALUE_WITHIN_WINDOW = 123.5f;
    private static final float VALUE_BEFORE_WINDOW = 987.5f;
    private static final float TEMPERATURE = 7.5f;
    private static final float HEIGHT = 211.5f;

    @Autowired
    private SampleDao sampleDao;
    @Autowired
    private SpotDao spotDao;

    @Test
    public void loggedOutUserShouldGetSamplesOfPublicSpotOfTheLast30Days() {
        Spot publicSpot = anyPublicSpot();
        persistSample(publicSpot, 29, VALUE_WITHIN_WINDOW, ApiMeasurementType.FLOW);
        persistSample(publicSpot, 31, VALUE_BEFORE_WINDOW, ApiMeasurementType.FLOW);

        getLastFewDays(getLoggedOutTemplateRequest(), publicSpot.spotId())
                .statusCode(HttpStatus.OK.value())
                .body("value", hasItem(VALUE_WITHIN_WINDOW))
                .body("value", not(hasItem(VALUE_BEFORE_WINDOW)));
    }

    @Test
    public void loggedInUserShouldGetSamplesOfPublicSpotNotInOwnList() {
        SpotId publicSpotId = anyPublicSpot().spotId();
        registerUser(TestUser.DAVE);
        getTemplateRequest(TestUser.DAVE).delete("/api/v1/spot/" + publicSpotId.getId())
                .then().statusCode(HttpStatus.OK.value());

        getLastFewDays(getTemplateRequest(TestUser.DAVE), publicSpotId)
                .statusCode(HttpStatus.OK.value());
    }

    @Test
    public void ownerShouldGetSamplesOfPrivateSpot() {
        SpotId privateSpotId = addPrivateSpot(TestUser.ALICE);

        getLastFewDays(getTemplateRequest(TestUser.ALICE), privateSpotId)
                .statusCode(HttpStatus.OK.value());
    }

    @Test
    public void privateSpotShouldNotBeFoundByOtherUser() {
        SpotId privateSpotId = addPrivateSpot(TestUser.ALICE);

        getLastFewDays(getTemplateRequest(TestUser.BOB), privateSpotId)
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    public void privateSpotShouldNotBeFoundByLoggedOutUser() {
        SpotId privateSpotId = addPrivateSpot(TestUser.ALICE);

        getLastFewDays(getLoggedOutTemplateRequest(), privateSpotId)
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    public void unknownSpotShouldNotBeFound() {
        getLastFewDays(getLoggedOutTemplateRequest(), new SpotId())
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    public void shouldReturnSamplesOfRequestedMeasurementType() {
        Spot publicSpot = anyPublicSpot();
        persistSample(publicSpot, 1, VALUE_WITHIN_WINDOW, ApiMeasurementType.FLOW);
        persistSample(publicSpot, 1, TEMPERATURE, ApiMeasurementType.TEMPERATURE);

        getLastFewDays(requestOfType(ApiMeasurementType.TEMPERATURE), publicSpot.spotId())
                .statusCode(HttpStatus.OK.value())
                .body("value", contains(TEMPERATURE))
                .body("measurementType", everyItem(is(ApiMeasurementType.TEMPERATURE.getValue())));
    }

    @Test
    public void shouldReturnMainMeasurementTypeOfSpotByDefault() {
        SpotId heightSpotId = addPrivateHeightSpot(TestUser.ALICE);
        Spot heightSpot = spotDao.get(heightSpotId);
        persistSample(heightSpot, 1, VALUE_WITHIN_WINDOW, ApiMeasurementType.FLOW);
        persistSample(heightSpot, 1, HEIGHT, ApiMeasurementType.HEIGHT);

        getLastFewDays(getTemplateRequest(TestUser.ALICE), heightSpotId)
                .statusCode(HttpStatus.OK.value())
                .body("value", contains(HEIGHT))
                .body("measurementType", everyItem(is(ApiMeasurementType.HEIGHT.getValue())));
    }

    @Test
    public void shouldReturnEmptyListIfThereAreNoSamplesOfRequestedMeasurementType() {
        getLastFewDays(requestOfType(ApiMeasurementType.HEIGHT), anyPublicSpot().spotId())
                .statusCode(HttpStatus.OK.value())
                .body("$", hasSize(0));
    }

    @ParameterizedTest
    @EnumSource(ApiMeasurementType.class)
    public void visibilityShouldNotDependOnRequestedMeasurementType(ApiMeasurementType measurementType) {
        SpotId publicSpotId = anyPublicSpot().spotId();
        SpotId privateSpotId = addPrivateSpot(TestUser.ALICE);
        RequestSpecification loggedOut = getLoggedOutTemplateRequest().queryParam("measurementType", measurementType);
        RequestSpecification owner = getTemplateRequest(TestUser.ALICE).queryParam("measurementType", measurementType);
        RequestSpecification otherUser = getTemplateRequest(TestUser.BOB).queryParam("measurementType", measurementType);

        getLastFewDays(loggedOut, publicSpotId).statusCode(HttpStatus.OK.value());
        getLastFewDays(owner, privateSpotId).statusCode(HttpStatus.OK.value());
        getLastFewDays(otherUser, privateSpotId).statusCode(HttpStatus.NOT_FOUND.value());
        getLastFewDays(loggedOut, privateSpotId).statusCode(HttpStatus.NOT_FOUND.value());
        getLastFewDays(loggedOut, new SpotId()).statusCode(HttpStatus.NOT_FOUND.value());
    }

    private RequestSpecification requestOfType(ApiMeasurementType measurementType) {
        return getLoggedOutTemplateRequest().queryParam("measurementType", measurementType);
    }

    private SpotId addPrivateHeightSpot(TestUser user) {
        UUID spotId = UUID.randomUUID();
        ApiSpot heightSpot = createApiSpot(spotId, "heightSpot").measurementType(ApiMeasurementType.HEIGHT);
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(new AddPrivateSpotRequest(heightSpot, 0)))
                .post("/api/v1/spot")
                .then()
                .statusCode(HttpStatus.OK.value());
        return new SpotId(spotId);
    }

    private ValidatableResponse getLastFewDays(RequestSpecification request, SpotId spotId) {
        return request.get("/api/v1/sample/lastFewDays/" + spotId.getId()).then();
    }

    private Spot anyPublicSpot() {
        return spotDao.getPublicSpots().getFirst();
    }

    private void persistSample(Spot spot, int daysAgo, double value, ApiMeasurementType measurementType) {
        OffsetDateTime timestamp = OffsetDateTime.now(ZoneOffset.UTC).minusDays(daysAgo);
        sampleDao.persistSamplesIfNotExist(List.of(
                new Sample(new SampleId(), spot.stationId(), timestamp, value, measurementType)));
    }
}
