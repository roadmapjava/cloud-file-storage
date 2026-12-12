package org.roadmap.cloudfilestorage.controller;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.roadmap.cloudfilestorage.AbstractIntegrationTest;
import org.roadmap.cloudfilestorage.dto.UserRequestDto;
import org.roadmap.cloudfilestorage.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AuthControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JsonMapper jsonMapper;
    @Autowired
    private AuthService authService;

    @Test
    void meWithoutCookieReturns401() throws Exception {
        mockMvc.perform(get("/api/user/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void signUpWithCorrectDataReturns201() throws Exception {
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("Ivan", "asd123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("ivan"))
                .andExpect(cookie().exists("SESSION"))
                .andExpect(cookie().httpOnly("SESSION", true))
                .andExpect(cookie().sameSite("SESSION", "Lax"));
    }

    @Test
    void signUpWithExistingLoginReturns409() throws Exception {
        authService.signUp(new UserRequestDto("Ivan", "asd123"));
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("IVAN", "asd123"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void signUpWithInvalidDataReturns400() throws Exception {
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("i", "asd"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void signInWithWrongPasswordReturns401() throws Exception {
        authService.signUp(new UserRequestDto("Ivan", "asd123"));
        mockMvc.perform(post("/api/auth/sign-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("IVAN", "asd1234"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meSuccessfulAccessAfterSignUpReturns200() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("IVAN", "asd123"))))
                .andExpect(status().isCreated())
                .andReturn();
        Cookie cookie = mvcResult.getResponse().getCookie("SESSION");
        mockMvc.perform(get("/api/user/me")
                        .cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("ivan"));
    }

    @Test
    void meAfterSignOutReturns204And401() throws Exception {
        MvcResult mvcResult = mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new UserRequestDto("Ivan", "asd123"))))
                .andExpect(status().isCreated())
                .andReturn();
        Cookie cookie = mvcResult.getResponse().getCookie("SESSION");
        mockMvc.perform(post("/api/auth/sign-out")
                        .cookie(cookie))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("SESSION", 0));
        mockMvc.perform(get("/api/user/me")
                        .cookie(cookie))
                .andExpect(status().isUnauthorized());
    }
}
