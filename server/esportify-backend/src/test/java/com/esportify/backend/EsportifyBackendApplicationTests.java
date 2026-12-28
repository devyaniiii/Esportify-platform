package com.esportify.backend;

import com.esportify.backend.entity.Scrim;
import com.esportify.backend.entity.Tournament;
import com.esportify.backend.repository.ScrimRepository;
import com.esportify.backend.repository.TournamentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import javax.sql.DataSource;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.hbm2ddl.halt_on_error=true",
    "spring.sql.init.mode=never",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.url=jdbc:h2:mem:esportify_test",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "app.seed.enabled=false",
    "app.cors.allowed-origins=http://localhost:5173",
    "jwt.expiration=3600000"
})
@ActiveProfiles("jwt-integration")
@Import(EsportifyBackendApplicationTests.IsolatedDatabase.class)
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
class EsportifyBackendApplicationTests {
    // Supply the database directly. Do not use the developer's Oracle datasource.
    @TestConfiguration(proxyBeanMethods = false)
    static class IsolatedDatabase {
        @Bean
        DataSource dataSource() {
            JdbcDataSource db = new JdbcDataSource();
            db.setURL("jdbc:h2:mem:esportify_" + UUID.randomUUID()
                    + ";DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER,USERS,ROLE,VALUE,KEY");
            db.setUser("sa");
            db.setPassword("");
            return db;
        }
    }

    @DynamicPropertySource
    static void jwt(DynamicPropertyRegistry properties) {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        String secret = Base64.getEncoder().encodeToString(bytes);
        properties.add("jwt.secret", () -> secret);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired DataSource database;
    @Autowired ScrimRepository scrims;
    @Autowired TournamentRepository tournaments;

    @Test
    void contextLoads() throws Exception {
        try (var connection = database.getConnection()) {
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:esportify_"));
        }
    }

    @Test
    void anonymousTeamAccessIsRejected() throws Exception {
        mvc.perform(get("/api/teams")).andExpect(status().isUnauthorized());
    }

    private JsonNode body(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsByteArray());
    }

    private String login(String name) throws Exception {
        String email = name + "@example.com";
        String password = "Test!" + UUID.randomUUID() + "7X";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("username", name, "email", email,
                        "password", password, "fullName", "Test Player"))))
                .andExpect(status().isCreated());
        JsonNode response = body(mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("email", email, "password", password))))
                .andExpect(status().isOk()));
        String token = response.path("token").asText("");
        if (token.isBlank()) token = response.path("accessToken").asText("");
        assertFalse(token.isBlank(), "Login response must contain a JWT");
        return "Bearer " + token;
    }

    private ResultActions create(String url, String auth, Object data) throws Exception {
        return mvc.perform(post(url).header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(data)));
    }

    private long team(String auth, String name, String bgmi) throws Exception {
        JsonNode result = body(create("/api/teams", auth, Map.of("teamName", name,
                "captainName", "Test Captain", "captainBgmiId", bgmi, "description", "Integration test"))
                .andExpect(status().isCreated()));
        long id = result.path("teamId").asLong();
        assertTrue(id > 0, "Team response must include teamId");
        return id;
    }

    @Test
    void playerCanReadProfileAndLogoutRevokesToken() throws Exception {
        String auth = login("profileplayer");
        mvc.perform(get("/api/users/me").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("profileplayer"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/auth/logout").header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/me").header("Authorization", auth))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void teamIsPrivateToItsOwner() throws Exception {
        String owner = login("teamowner");
        String other = login("otherplayer");
        long id = team(owner, "Test Warriors", "9000000001");
        mvc.perform(get("/api/teams/" + id).header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.teamName").value("Test Warriors"));
        mvc.perform(get("/api/teams").header("Authorization", other))
                .andExpect(status().isOk()).andExpect(content().json("[]", true));
        int code = mvc.perform(get("/api/teams/" + id).header("Authorization", other))
                .andReturn().getResponse().getStatus();
        assertTrue(code == 403 || code == 404, "Expected 403 or 404 for another player, got " + code);
    }

    @Test
    void scrimBookingRejectsDuplicateAndRestoresSlot() throws Exception {
        String auth = login("scrimplayer");
        long teamId = team(auth, "Scrim Squad", "9000000002");
        Scrim s = new Scrim();
        s.setTitle("Test Scrim");
        s.setOrganizer("Test Organizer");
        s.setMapList(java.util.List.of("Erangel"));
        s.setMode("Squad");
        s.setDate(LocalDate.now().plusDays(10));
        s.setTime(LocalTime.of(18, 0));
        s.setSlots(25);
        long id = scrims.saveAndFlush(s).getId();
        var data = Map.of("teamId", teamId, "scrimId", id);
        JsonNode result = body(create("/api/bookings", auth, data).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED")));
        long booking = result.path("bookingId").asLong();
        assertTrue(booking > 0);
        assertEquals(1, scrims.findById(id).orElseThrow().getFilled().intValue());
        create("/api/bookings", auth, data).andExpect(status().isConflict());
        assertEquals(1, scrims.findById(id).orElseThrow().getFilled().intValue());
        mvc.perform(patch("/api/bookings/" + booking + "/cancel").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        assertEquals(0, scrims.findById(id).orElseThrow().getFilled().intValue());
    }

    @Test
    void tournamentRegistrationAndCancellationUpdateSlots() throws Exception {
        String auth = login("tourneyplayer");
        long teamId = team(auth, "Tournament Squad", "9000000003");
        Tournament t = new Tournament();
        t.setTitle("Test Championship");
        t.setOrganizer("Test Organizer");
        t.setMapList(java.util.List.of("Erangel"));
        t.setMode("Squad");
        t.setStartDate(LocalDate.now().plusDays(12));
        t.setEndDate(LocalDate.now().plusDays(14));
        t.setTime(LocalTime.of(18, 0));
        t.setSlots(25);
        long id = tournaments.saveAndFlush(t).getId();
        var data = Map.of("teamId", teamId, "tournamentId", id);
        String path = "/api/tournament-registrations";
        JsonNode result = body(create(path, auth, data).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REGISTERED")));
        long registration = result.path("registrationId").asLong();
        assertTrue(registration > 0);
        assertEquals(1, tournaments.findById(id).orElseThrow().getFilled().intValue());
        mvc.perform(patch(path + "/" + registration + "/cancel").header("Authorization", auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        assertEquals(0, tournaments.findById(id).orElseThrow().getFilled().intValue());
    }
}
