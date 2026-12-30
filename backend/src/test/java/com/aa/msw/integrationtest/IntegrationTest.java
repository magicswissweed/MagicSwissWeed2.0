package com.aa.msw.integrationtest;

import com.aa.msw.TestcontainersConfiguration;
import com.aa.msw.database.helpers.id.SpotId;
import com.aa.msw.gen.api.AddPrivateSpotRequest;
import com.aa.msw.gen.api.ApiMeasurementType;
import com.aa.msw.gen.api.ApiSpot;
import com.aa.msw.helper.PublicSpotListConfiguration;
import com.aa.msw.model.Country;
import com.google.gson.Gson;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static com.aa.msw.database.helpers.EnumConverterHelper.apiStationId;
import static io.restassured.RestAssured.given;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.flyway.clean-disabled=false",
                "spring.jpa.hibernate.ddl-auto=none",
                "spring.task.scheduling.enabled=false"
        }
)
@Import(TestcontainersConfiguration.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class IntegrationTest {

    @LocalServerPort
    public int port;

    @Autowired
    public PublicSpotListConfiguration publicSpotListConfiguration;

    @BeforeEach
    public void setupRestAssured() {
        RestAssured.port = port;
    }

    /**
     * This method now only handles data seeding.
     * Schema cleaning/migration is handled by the MigrationStrategy below during startup.
     */
    @BeforeAll
    public void seedData() {
        publicSpotListConfiguration.persistPublicSpots();
    }

    /**
     * Configuration to ensure Flyway cleans and migrates as part of the Spring startup lifecycle.
     * This is significantly more robust than calling clean() manually in @BeforeAll.
     */
    @Configuration
    static class FlywayTestConfiguration {
        @Bean
        public FlywayMigrationStrategy cleanMigrationStrategy() {
            return flyway -> {
                flyway.clean();
                flyway.migrate();
            };
        }
    }

    protected void registerUser(TestUser user) {
        getTemplateRequest(user)
                .post("/api/v1/user/register")
                .then()
                .statusCode(HttpStatus.OK.value());
    }

    protected SpotId addPrivateSpot(TestUser user) {
        UUID spotId = UUID.randomUUID();
        getTemplateRequest(user)
                .contentType(ContentType.JSON)
                .body(new Gson().toJson(new AddPrivateSpotRequest(createApiSpot(spotId, "someSpotName"), 0)))
                .post("/api/v1/spot")
                .then()
                .statusCode(HttpStatus.OK.value());
        return new SpotId(spotId);
    }

    protected ApiSpot createApiSpot(UUID spotId, String name) {
        return new ApiSpot(
                spotId,
                name,
                apiStationId(Country.CH, "2018"),
                ApiSpot.SpotTypeEnum.RIVER_SURF,
                false,
                ApiMeasurementType.FLOW,
                20.0,
                30.0,
                null,
                false
        );
    }

    protected RequestSpecification getTemplateRequest(TestUser user) {
        return getLoggedOutTemplateRequest()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + user.token());
    }

    protected RequestSpecification getLoggedOutTemplateRequest() {
        return given().port(port);
    }
}
