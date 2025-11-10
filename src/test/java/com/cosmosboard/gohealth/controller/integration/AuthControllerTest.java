package com.cosmosboard.gohealth.controller.integration;

import com.cosmosboard.gohealth.config.SpringBootTestConfig;
import com.cosmosboard.gohealth.controller.AuthController;
import com.cosmosboard.gohealth.dto.request.auth.LoginRequest;
import com.cosmosboard.gohealth.exception.handler.AppExceptionHandler;
import com.cosmosboard.gohealth.security.JwtTokenProvider;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTestConfig
@DisplayName("Integration Tests for AuthController")
public class AuthControllerTest {
    @Autowired AuthController authController;
    @Autowired AppExceptionHandler appExceptionHandler;
    @Autowired MessageSourceService messageSource;
    @Autowired AuthenticationManager authenticationManager;
    @Autowired UserService userService;
    @Autowired JwtTokenProvider jwtTokenProvider;
    @Autowired ObjectMapper objectMapper;
    private MockMvc mockMvc;

    @BeforeEach
    void beforeEach() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(appExceptionHandler)
                .build();
    }

    @Nested
    @Order(1)
    @DisplayName("Test class for login scenarios")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class LoginTest {
        LoginRequest loginRequest = new LoginRequest();

        @Test
        @Order(1)
        @DisplayName("422 is expected since request body is not valid")
        void givenInvalidSchema_whenLogin_thenReturnUnprocessableEntity() throws Exception {
            // Given
            RequestBuilder requestBuilder = MockMvcRequestBuilders
                    .post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(writeValueAsString(loginRequest));
            // When
            ResultActions perform = mockMvc.perform(requestBuilder);
            // Then
            perform
                .andExpect(MockMvcResultMatchers.status().isUnprocessableEntity())
                .andExpect(MockMvcResultMatchers.jsonPath("$.error.message",
                IsEqual.equalTo("Validation error!")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.error.items.email",
                IsEqual.equalTo("{not_blank}")));
        }

        @Test
        @Order(2)
        @DisplayName("Unauthorized is expected since credentials are not valid")
        void givenInvalidCredentials_whenLogin_thenReturnUnauthorized() throws Exception {
            // Given
            loginRequest.setEmail("email@email.com");
            loginRequest.setPassword("1Password.");
            RequestBuilder requestBuilder = MockMvcRequestBuilders
                    .post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(writeValueAsString(loginRequest));
            // When
            ResultActions perform = mockMvc.perform(requestBuilder);
            // Then
            perform
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.error.status",
                    IsEqual.equalTo(HttpStatus.NOT_FOUND.value())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.error.message",
                    IsEqual.equalTo("User not found!")));
        }

        @Test
        @Order(3)
        @DisplayName("Happy path")
        @Transactional
        void given_whenLogin_thenReturn200() throws Exception {
            // Given
            loginRequest.setEmail("user@example3.com");
            loginRequest.setPassword("Secret1.");

            RequestBuilder requestBuilder = MockMvcRequestBuilders
                    .post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(writeValueAsString(loginRequest));
            // When
            ResultActions perform = mockMvc.perform(requestBuilder);
            // Then
            perform
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.token",IsNull.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.refreshToken",IsNull.notNullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.expiresIn",
                    IsEqual.equalTo(jwtTokenProvider.getJwtExpiresIn().intValue())));
        }
    }

    /**
     * @param value -- an object that want to be serialized
     * @return -- string
     * @throws JsonProcessingException -- throws JsonProcessingException
     */
    private String writeValueAsString(Object value) throws JsonProcessingException {
        return objectMapper.writeValueAsString(value);
    }
}
