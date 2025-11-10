package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.user.UpdateAvatarRequest;
import com.cosmosboard.gohealth.dto.request.user.ActivateGsmRequest;
import com.cosmosboard.gohealth.dto.response.user.AvatarResponse;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.dto.request.user.UpdatePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateProfileRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.SuccessResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/account")
@Tag(name = "Account", description = "Account API")
@SecurityRequirement(name = "bearerAuth")
public class AccountController extends BaseController {
    private final UserService userService;

    private final MessageSourceService messageSourceService;

    @GetMapping("/me")
    @Operation(summary = "Me Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse me() {
        User user = getUser();
        return UserResponse.convert(user);
    }

    @PatchMapping("/profile")
    @Operation(summary = "Update profile Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse profile(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to profile update", required = true)
        @RequestBody @Validated final UpdateProfileRequest request
    ) {
        User user = getUser();
        return UserResponse.convert(userService.updateProfile(user.getId(), request));
    }

    @PatchMapping("/password")
    @Operation(summary = "Update password Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema =
            @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse password(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to update password", required = true)
        @RequestBody @Validated final UpdatePasswordRequest request
    ) {
        User user = getUser();
        userService.updatePassword(user.getId(), request);

        return SuccessResponse.builder()
            .message(messageSourceService.get("your_password_updated")).build();
    }

    @PostMapping("/resend-gsm-activation")
    @Operation(summary = "Resend GSM Activation Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema =
            @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse resendGsmActivation() {
        User user = getUser();
        userService.resendGsmActivationById(user.getId());

        return SuccessResponse.builder()
            .message(messageSourceService.get("gsm_activation_code_sent")).build();
    }

    @PostMapping("/activate-gsm")
    @Operation(summary = "Activate GSM Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema =
            @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse activateGsm(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to activate GSM", required = true)
        @RequestBody @Validated final ActivateGsmRequest request
    ) {
        User user = getUser();
        userService.activateGsm(user.getId(), request.getToken());

        return SuccessResponse.builder()
            .message(messageSourceService.get("your_gsm_activated")).build();
    }

    @PatchMapping(path = "/avatar", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Update Avatar Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = AvatarResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AvatarResponse avatar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to avatar update", required = true)
            @ModelAttribute @Validated final UpdateAvatarRequest request) {
        User user = getUser();
        user = userService.updateAvatar(user.getId(), request);
        return AvatarResponse.builder().avatar(user.getAvatar()).build();
    }

    @DeleteMapping("/avatar")
    @Operation(summary = "Delete Avatar Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "deleted operation",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Avatar not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> avatar() {
        User user = getUser();
        userService.deleteAvatar(user.getId());
        return ResponseEntity.noContent().build();
    }

    /**
     * Get current user
     *
     * @return User entity retrieved from db
     */
    private User getUser() {
        return userService.getUser();
    }
}