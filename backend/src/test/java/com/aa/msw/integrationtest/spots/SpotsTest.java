package com.aa.msw.integrationtest.spots;

import com.aa.msw.database.helpers.id.SampleId;
import com.aa.msw.database.repository.dao.SampleDao;
import com.aa.msw.database.repository.dao.SpotDao;
import com.aa.msw.gen.api.AddPrivateSpotRequest;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiSpot;
import com.aa.msw.model.Country;
import com.aa.msw.model.Sample;
import com.aa.msw.model.Spot;
import com.aa.msw.integrationtest.IntegrationTest;
import com.aa.msw.integrationtest.TestUser;
import com.google.gson.Gson;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static com.aa.msw.database.helpers.EnumConverterHelper.apiStationId;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;

public class SpotsTest extends IntegrationTest {
    public static final String API_PREFIX = "/api/v1";
    public static final String ALL_SPOTS_URL = API_PREFIX + "/spots";
    public static final String SPOT_URL = API_PREFIX + "/spot";

    @Autowired
    private SampleDao sampleDao;
    @Autowired
    private SpotDao spotDao;

    @Test
    public void shouldBeAbleToFetchAllSpots() {
        getTemplateRequest(TestUser.THE_ONE)
                .get(ALL_SPOTS_URL)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("spots", hasSize(5))
                // the link to the data source of the station is delivered by the backend
                .body("spots.station.sourceLink", everyItem(startsWith("https://example.org/station/")));
    }

    @Test
    public void shouldContainCurrentSampleOfEveryAvailableMeasurementType() {
        List<Spot> publicSpots = spotDao.getPublicSpots();
        Spot spotWithAllTypes = publicSpots.getFirst();
        Spot spotWithFlowOnly = publicSpots.getLast();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(1);
        sampleDao.persistSamplesIfNotExist(List.of(
                new Sample(new SampleId(), spotWithAllTypes.stationId(), now, 7.5, ApiMeasurementType.TEMPERATURE),
                new Sample(new SampleId(), spotWithAllTypes.stationId(), now.minusHours(1), 6.5, ApiMeasurementType.TEMPERATURE),
                new Sample(new SampleId(), spotWithAllTypes.stationId(), now, 211.5, ApiMeasurementType.HEIGHT),
                new Sample(new SampleId(), spotWithAllTypes.stationId(), now, 73.5, ApiMeasurementType.FLOW),
                new Sample(new SampleId(), spotWithFlowOnly.stationId(), now, 42.5, ApiMeasurementType.FLOW)
        ));

        getLoggedOutTemplateRequest()
                .get(ALL_SPOTS_URL)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(currentSamplesOf(spotWithAllTypes) + ".measurementType", contains("FLOW", "HEIGHT", "TEMPERATURE"))
                .body(currentSamplesOf(spotWithAllTypes) + ".value", contains(73.5f, 211.5f, 7.5f))
                .body(currentSamplesOf(spotWithFlowOnly) + ".measurementType", contains("FLOW"))
                .body(currentSamplesOf(spotWithFlowOnly) + ".value", contains(42.5f));
    }

    private static String currentSamplesOf(Spot spot) {
        return "find { it.id == '" + spot.spotId().getId() + "' }.currentSamples";
    }

    @Test
    public void shouldBeAbleToAddPrivateSpot() {
        getTemplateRequest(TestUser.THE_ONE)
                .contentType(ContentType.JSON)
                .when().body(
                        new Gson().toJson(
                                new AddPrivateSpotRequest(
                                        new ApiSpot(
                                                UUID.randomUUID(),
                                                "someSpotName",
                                                apiStationId(Country.CH, "2018"),
                                                ApiSpot.SpotTypeEnum.RIVER_SURF,
                                                false,
                                                ApiMeasurementType.FLOW,
                                                20.0,
                                                30.0,
                                                null,
                                                false
                                        ),
                                        0
                                )
                        )
                )
                .post(SPOT_URL)
                .then()
                .statusCode(HttpStatus.OK.value());

        getTemplateRequest(TestUser.THE_ONE)
                .get(ALL_SPOTS_URL)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("spots", hasSize(6));
    }
}
