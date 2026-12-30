package com.aa.msw.auth;

import com.aa.msw.api.WebConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The integration tests run with the permissive TestSecurityConfiguration, so the production
 * SecurityConfiguration is only covered here.
 */
@WebMvcTest(
        controllers = SecurityConfigurationTest.DummyController.class,
        properties = "spring.profiles.active=securitytest"
)
@Import({SecurityConfiguration.class, WebConfig.class, SecurityConfigurationTest.DummyController.class})
class SecurityConfigurationTest {

    private static final String ORIGIN = "https://msw.ponteshare.ch";
    private static final String SPOT_NOTES_PATH = "/api/v1/spot/00000000-0000-0000-0000-000000000000/notes";
    private static final String LAST_FEW_DAYS_SAMPLES_PATH = "/api/v1/sample/lastFewDays/00000000-0000-0000-0000-000000000000";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private RequestUserLoader requestUserLoader;

    @Test
    void preflightIsAnsweredWithoutAuthentication() throws Exception {
        mvc.perform(options("/api/v1/spot")
                        .header("Origin", ORIGIN)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    void publicEndpointIsReachableWithoutAuthentication() throws Exception {
        mvc.perform(get("/api/v1/spots/public").header("Origin", ORIGIN))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    void lastFewDaysSamplesAreReachableWithoutAuthentication() throws Exception {
        mvc.perform(get(LAST_FEW_DAYS_SAMPLES_PATH).header("Origin", ORIGIN))
                .andExpect(status().isOk());
    }

    @Test
    void lastFewDaysSamplesWithInvalidTokenAreRejected() throws Exception {
        when(jwtDecoder.decode("invalid")).thenThrow(new BadJwtException("invalid"));

        mvc.perform(get(LAST_FEW_DAYS_SAMPLES_PATH).header("Origin", ORIGIN).header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/user").header("Origin", ORIGIN))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void exportingUserDataRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/v1/user/export").header("Origin", ORIGIN))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletingUserWithoutTokenIsRejectedByCsrfProtection() throws Exception {
        mvc.perform(delete("/api/v1/user").header("Origin", ORIGIN))
                .andExpect(status().isForbidden());
    }

    @Test
    void deletingUserWithInvalidTokenIsRejected() throws Exception {
        when(jwtDecoder.decode("invalid")).thenThrow(new BadJwtException("invalid"));

        mvc.perform(delete("/api/v1/user").header("Origin", ORIGIN).header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updatingSpotNotesWithoutTokenIsRejectedByCsrfProtection() throws Exception {
        mvc.perform(patch(SPOT_NOTES_PATH).header("Origin", ORIGIN))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatingSpotNotesWithInvalidTokenIsRejected() throws Exception {
        when(jwtDecoder.decode("invalid")).thenThrow(new BadJwtException("invalid"));

        mvc.perform(patch(SPOT_NOTES_PATH).header("Origin", ORIGIN).header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @RestController
    static class DummyController {
        @GetMapping("/api/v1/spots/public")
        String publicSpots() {
            return "ok";
        }

        @GetMapping("/api/v1/sample/lastFewDays/{spotId}")
        String lastFewDaysSamples() {
            return "ok";
        }

        @GetMapping("/api/v1/user")
        String user() {
            return "ok";
        }
    }
}
