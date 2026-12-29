package com.aa.msw.integrationtest.sample;

import com.aa.msw.database.helpers.id.SampleId;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.database.repository.dao.SampleDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.aa.msw.model.Sample;
import com.aa.msw.model.Spot;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

public class LastFewDaysSamplesTest extends IntegrationTest {

    private static final float VALUE_WITHIN_WINDOW = 123.5f;
    private static final float VALUE_BEFORE_WINDOW = 987.5f;

    @Autowired
    private SampleDao sampleDao;
    @Autowired
    private SpotDao spotDao;

    @Test
    public void loggedOutUserShouldGetSamplesOfPublicSpotOfTheLast30Days() {
        Spot publicSpot = anyPublicSpot();
        persistFlowSample(publicSpot, 29, VALUE_WITHIN_WINDOW);
        persistFlowSample(publicSpot, 31, VALUE_BEFORE_WINDOW);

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

    private ValidatableResponse getLastFewDays(RequestSpecification request, SpotId spotId) {
        return request.get("/api/v1/sample/lastFewDays/" + spotId.getId()).then();
    }

    private Spot anyPublicSpot() {
        return spotDao.getPublicSpots().getFirst();
    }

    private void persistFlowSample(Spot spot, int daysAgo, double value) {
        OffsetDateTime timestamp = OffsetDateTime.now(ZoneOffset.UTC).minusDays(daysAgo);
        sampleDao.persistSamplesIfNotExist(List.of(
                new Sample(new SampleId(), spot.stationId(), timestamp, value, ApiMeasurementType.FLOW)));
    }
}
