package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.user.ChangePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.ResetPasswordRequest;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.AuthService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.dto.request.auth.RegisterRequest;
import com.cosmosboard.gohealth.dto.request.auth.ResendActivationEmailRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.SuccessResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.dto.request.auth.LoginRequest;
import com.cosmosboard.gohealth.dto.request.auth.RefreshRequest;
import com.cosmosboard.gohealth.dto.response.auth.TokenResponse;
import com.cosmosboard.gohealth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@Slf4j
@Validated
@RequestMapping("/v1/auth")
@Tag(name = "Authentication", description = "AUTH API")
public class AuthController extends BaseController {
    private final MessageSourceService messageSourceService;

    private final UserService userService;

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login Endpoint", tags = {"Authentication"}, responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TokenResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad credentials",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public TokenResponse login(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to login", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
        @RequestBody @Valid @NonNull final LoginRequest request
    ) {
        TokenResponse login = authService.login(request.getEmail(), request.getPassword());
        login.setUser(UserResponse.convert(userService.getUser()));
        return login;
    }

    @PostMapping("/register")
    @Operation(summary = "Register Endpoint", tags = {"Authentication"}, responses = {
        @ApiResponse(responseCode = "201", description = "successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad credentials",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> register(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to register", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
        @RequestBody @Valid @NonNull final RegisterRequest request
    ) {
        if (userService.existsByEmail(request.getEmail())) {
            String message = messageSourceService.get("email_already_using");
            log.error(message);
            throw new BadRequestException(message);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.convert(userService.register(request)));
    }

    @PostMapping("/resend-email-activation")
    @Operation(summary = "Resend E-mail Activation Endpoint", tags = {"Authentication"}, responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad credentials",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse resendEmailActivation(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to resend activation e-mail endpoint", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
        @RequestBody @Valid @NonNull final ResendActivationEmailRequest request
    ) {
        userService.resendEmailActivationByEmail(request.getEmail());
        return SuccessResponse.builder().message(messageSourceService.get("activation_email_sent")).build();
    }

    @PostMapping("/activate-email/{token}")
    @Operation(summary = "E-mail Activation Endpoint", tags = {"Authentication"}, responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Bad credentials",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse activateEmail(
        @Parameter(description = "token variable", required = true, in = ParameterIn.PATH) @PathVariable final String token
    ) {
        userService.activateEmail(token);
        return SuccessResponse.builder().message(messageSourceService.get("your_email_activated")).build();
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh Token Endpoint", tags = {"Authentication"}, responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = TokenResponse.class))),
        @ApiResponse(responseCode = "401", description = "Bad credentials",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public TokenResponse refresh(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to new token", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
        @RequestBody @Valid @NonNull final RefreshRequest request
    ) {
        return authService.refresh(request.getToken());
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset Password Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse resetPassword(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to reset password", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
        @RequestBody @Valid @NonNull final ResetPasswordRequest request
    ) {
        userService.passwordReset(request);
        return SuccessResponse.builder().message(messageSourceService.get("password_reset_link_sent")).build();
    }

    @PostMapping("/change-password/{token}")
    @Operation(summary = "Change Password Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Successful operation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse changePassword(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to change password", required = true,
            content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)}) @RequestBody @Valid @NonNull final ChangePasswordRequest request,
        @Parameter(description = "Request body to change password", required = true, in = ParameterIn.PATH) @PathVariable final String token
    ) {
        userService.changePassword(request, token);
        return SuccessResponse.builder().message(messageSourceService.get("password_changed_success")).build();
    }
}