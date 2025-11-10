package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.auth.LoginRequest;
import com.cosmosboard.gohealth.dto.request.auth.RefreshRequest;
import com.cosmosboard.gohealth.dto.request.auth.RegisterRequest;
import com.cosmosboard.gohealth.dto.request.auth.ResendActivationEmailRequest;
import com.cosmosboard.gohealth.dto.request.user.ChangePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.ResetPasswordRequest;
import com.cosmosboard.gohealth.dto.response.auth.TokenResponse;
import com.cosmosboard.gohealth.dto.response.SuccessResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.service.AuthService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for AuthController")
public class AuthControllerTest {
    @InjectMocks AuthController authController;
    @Mock MessageSourceService messageSourceService;
    @Mock AuthService authService;
    @Mock UserService userService;
    private final User user = Factory.createUser();

    @Nested
    @DisplayName("Test class for login scenarios")
    class LoginTest {
        private final LoginRequest loginRequest = Factory.createLoginRequest();
        private final TokenResponse tokenResponse = TokenResponse.builder().build();

        @Test
        @DisplayName("Happy Path")
        void givenLoginRequest_whenLogin_thenAssertBody() {
            // Given
            when(authService.login(loginRequest.getEmail(), loginRequest.getPassword()))
                    .thenReturn(tokenResponse);
            when(userService.getUser()).thenReturn(user);
            // When
            TokenResponse response = authController.login(loginRequest);
            // Then
            assertNotNull(response);
            assertEquals(tokenResponse, response);
        }
    }

    @Nested
    @DisplayName("Test class for register scenarios")
    class RegisterTest {

        private final RegisterRequest registerRequest = Factory.createRegisterRequest();

        @Test
        void givenRegisterRequest_whenRegisterWithEmailExist_thenThrowsBadRequestException () {
            //Given
            when(userService.existsByEmail(registerRequest.getEmail()))
                    .thenReturn(true);
            when(messageSourceService.get("email_already_using"))
                    .thenReturn("TEST");
            //When
            Executable response = () -> authController.register(registerRequest);
            //Then
            BadRequestException exception = Assertions.assertThrows(BadRequestException.class, response);
            Assertions.assertEquals("TEST", exception.getMessage());
        }
        @Test
        @DisplayName("Happy Path")
        void givenRegisterRequest_whenRegister_thenAssertBody() {
            // Given
            doReturn(user).when(userService).register(registerRequest);
            // When
            ResponseEntity<UserResponse> response = authController.register(registerRequest);
            // Then
            assertNotNull(response);
            assertNotNull(response.getBody());
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(user.getId(), response.getBody().getId());
            assertEquals(user.getEmail(), response.getBody().getEmail());
            assertEquals(user.getName(), response.getBody().getName());
            assertEquals(user.getLastName(), response.getBody().getLastName());
            assertEquals(user.getGender().name(), response.getBody().getGender());
            assertEquals(user.getRoles().size(), response.getBody().getRoles().size());
            assertTrue(response.getBody().getRoles().stream().findFirst().isPresent());
            assertTrue(user.getRoles().stream().findFirst().isPresent());
            assertEquals(user.getRoles().stream().findFirst().get().getName().toString(),
                response.getBody().getRoles().stream().findFirst().get());
        }
    }

    @Nested
    @DisplayName("Test class for resend activation e-mail scenarios")
    class ResendActivationEmailTest {
        private final ResendActivationEmailRequest activationEmailRequest = Factory.createResendActivationEmailRequest();

        @Test
        @DisplayName("Happy Path")
        void givenResendActivationEmailRequest_whenResendActivation_thenAssertBody() {
            // Given
            Mockito.doReturn("Activation e-mail sent!").when(messageSourceService)
                .get("activation_email_sent");
            // When
            SuccessResponse response = authController.resendEmailActivation(activationEmailRequest);
            // Then
            assertNotNull(response);
            assertEquals("Activation e-mail sent!", response.getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for activation scenarios")
    class ActivationTest {
        @Test
        @DisplayName("Happy Path")
        void givenToken_whenActivateEmail_thenAssertBody() {
            // Given
            Mockito.doReturn("Your e-mail activated successfully!").when(messageSourceService)
                .get("your_email_activated");
            // When
            SuccessResponse response = authController.activateEmail("token");
            // Then
            assertNotNull(response);
            assertEquals("Your e-mail activated successfully!", response.getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for refresh scenarios")
    class RefreshTest {
        private final RefreshRequest refreshRequest = Factory.createRefreshRequest();
        private final TokenResponse tokenResponse = TokenResponse.builder().build();

        @Test
        @DisplayName("Happy Path")
        void givenRefreshRequest_whenRefresh_thenAssertBody() {
            // Given
            doReturn(tokenResponse).when(authService).refresh(refreshRequest.getToken());
            // When
            TokenResponse response = authController.refresh(refreshRequest);
            // Then
            assertNotNull(response);
            assertEquals(tokenResponse, response);
        }
    }

    @Nested
    @DisplayName("Test class for reset password scenarios")
    class ResetPasswordTest {
        @Test
        void givenResetPasswordRequest_whenResetPassword_thenAssertResponse() {
            // Given
            String expectedMessage = "Password reset link sent";
            ResetPasswordRequest resetPasswordRequest = Factory.createResetPasswordRequest();
            when(messageSourceService.get("password_reset_link_sent")).thenReturn(expectedMessage);

            // When
            SuccessResponse response = authController.resetPassword(resetPasswordRequest);

            // Then
            assertNotNull(response);
            assertEquals(expectedMessage, response.getMessage());
            verify(userService).passwordReset(resetPasswordRequest);
            verify(messageSourceService).get("password_reset_link_sent");
            verifyNoMoreInteractions(userService, messageSourceService);
        }
    }

    @Nested
    @DisplayName("Test class for change password scenarios")
    class ChangePasswordTest {
        @Test
        void givenChangePasswordRequestAndToken_whenChangePassword_thenAssertResponse() {
            // Given
            String token = "sampleToken";
            String expectedMessage = "Password changed successfully";
            ChangePasswordRequest changePasswordRequest = Factory.createChangePasswordRequest();
            when(messageSourceService.get("password_changed_success")).thenReturn(expectedMessage);

            // When
            SuccessResponse response = authController.changePassword(changePasswordRequest, token);

            // Then
            assertNotNull(response);
            assertEquals(expectedMessage, response.getMessage());
            verify(userService).changePassword(changePasswordRequest, token);
            verify(messageSourceService).get("password_changed_success");
            verifyNoMoreInteractions(userService, messageSourceService);
        }
    }
}
