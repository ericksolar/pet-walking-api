package com.erick.pet_walking_api.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.erick.pet_walking_api.dto.request.CreateUserRequest;
import com.erick.pet_walking_api.repository.RefreshTokenRepository;
import com.erick.pet_walking_api.service.UserService;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = { "jwt.expiration-minutes=20", "jwt.refresh-expiration-days=7" })
@AutoConfigureMockMvc
@Transactional // cada test deshace sus datos al terminar
class AuthControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    UserService userService;
    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    private String email;
    private Long userId;

    @BeforeEach
    void registrarUsuario() {
        email = "auth-" + UUID.randomUUID() + "@test.cl";
        userId = userService.register(
                new CreateUserRequest("Ana", "Test", email, "password123", null, null)).id();
    }

    @Test
    void login_devuelveAccesoDe20MinutosYGuardaSoloElHash() throws Exception {
        String body = login();

        assertThat(JsonPath.<Integer>read(body, "$.expiresIn")).isEqualTo(20 * 60);
        assertThat(JsonPath.<Integer>read(body, "$.refreshExpiresIn")).isEqualTo(7 * 24 * 3600);
        String refresh = JsonPath.read(body, "$.refreshToken");
        assertThat(refreshTokenRepository.findAll())
                .filteredOn(t -> t.getUser().getId().equals(userId))
                .singleElement()
                .satisfies(t -> assertThat(t.getTokenHash()).hasSize(64).isNotEqualTo(refresh));
    }

    @Test
    void refresh_devuelveUnTokenDeAccesoQueFunciona() throws Exception {
        String refresh = JsonPath.read(login(), "$.refreshToken");

        String body = send("refresh", refresh).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String access = JsonPath.read(body, "$.token");
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void logout_cierraSoloEsaSesionYSePuedeRepetir() throws Exception {
        String pc = JsonPath.read(login(), "$.refreshToken");
        String celular = JsonPath.read(login(), "$.refreshToken");

        send("logout", pc).andExpect(status().isNoContent());
        send("logout", pc).andExpect(status().isNoContent());

        send("refresh", pc).andExpect(status().isUnauthorized());
        send("refresh", celular).andExpect(status().isOk());
    }

    @Test
    void refresh_rechazaTokenCaducado() throws Exception {
        String refresh = JsonPath.read(login(), "$.refreshToken");
        var session = refreshTokenRepository.findAll().stream()
                .filter(t -> t.getUser().getId().equals(userId)).findFirst().orElseThrow();
        ReflectionTestUtils.setField(session, "expiresAt", Instant.now().minus(Duration.ofMinutes(1)));

        send("refresh", refresh).andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_rechazaCuentaEliminada() throws Exception {
        String refresh = JsonPath.read(login(), "$.refreshToken");
        userService.delete(userId);

        send("refresh", refresh).andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_rechazaTokenInventadoOVacio() throws Exception {
        send("refresh", "no-existe").andExpect(status().isUnauthorized());
        send("refresh", "").andExpect(status().isBadRequest());
    }

    private String login() throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions send(String action, String refreshToken) throws Exception {
        return mvc.perform(post("/api/auth/" + action).contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\":\"" + refreshToken + "\"}"));
    }
}
