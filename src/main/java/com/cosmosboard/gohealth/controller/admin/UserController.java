package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.user.CreateUserRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateAvatarRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateUserRequest;
import com.cosmosboard.gohealth.dto.response.user.AvatarResponse;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.SuccessResponse;
import com.cosmosboard.gohealth.dto.response.user.UsersPaginationResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.UserCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import com.cosmosboard.gohealth.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.validation.constraints.Pattern;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

// TODO: invite employee to company who does not have any company
@RestController("AdminUserController")
@RequestMapping("/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "Admin - Users API")
@Validated
@Slf4j
@SecurityRequirement(name = "bearerAuth")
public class UserController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "email", "title", "name", "lastname", "createdAt", "updatedAt"};

    private final UserService userService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "Users List Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Users List",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = UsersPaginationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true)))
    })
    public UsersPaginationResponse list(
        @Parameter(name = "roles", description = "Roles", example = "ADMIN,USER")
        @RequestParam(required = false) final List<String> roles,
        @Parameter(name = "genders", description = "Genders", example = "MALE,FEMALE")
        @RequestParam(required = false) final List<String> genders,
        @Parameter(name = "birthDateStart", description = "Birth date start", example = "2022-01-01")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate birthDateStart,
        @Parameter(name = "birthDateEnd", description = "Birth date end", example = "2022-01-01")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate birthDateEnd,
        @Parameter(name = "createdAtStart", description = "Created date start", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime createdAtStart,
        @Parameter(name = "createdAtEnd", description = "Created date end", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime createdAtEnd,
        @Parameter(name = "isAvatar", description = "Is avatar?", example = "true")
        @RequestParam(required = false) final Boolean isAvatar,
        @Parameter(name = "isEmailActivated", description = "Is e-mail activated?", example = "true")
        @RequestParam(required = false) final Boolean isEmailActivated,
        @Parameter(name = "isBlocked", description = "Is blocked?", example = "true")
        @RequestParam(required = false) final Boolean isBlocked,
        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,
        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) final Integer page,
        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) final Integer size,
        @Parameter(name = "sortBy", description = "Sort by column", example = "createdAt")
        @RequestParam(defaultValue = "createdAt", required = false) final String sortBy,
        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string",
            allowableValues = {"asc", "desc"}, defaultValue = "asc"))
        @RequestParam(defaultValue = "asc", required = false) @Pattern(regexp = "asc|desc") final String sort
    ) {
        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            String message = messageSourceService.get("invalid_sort_column");
            log.error(message);
            throw new BadRequestException(message);
        }

        Page<User> users = userService.findAll(
            UserCriteria.builder()
                .roles(roles != null ? roles.stream().map(AppConstants.RoleEnum::getByName).toList() : null)
                .genders(genders != null ? genders.stream().map(AppConstants.GenderEnum::getByName).toList() : null)
                .birthDateStart(birthDateStart)
                .birthDateEnd(birthDateEnd)
                .createdAtStart(createdAtStart)
                .createdAtEnd(createdAtEnd)
                .isAvatar(isAvatar)
                .isEmailActivated(isEmailActivated)
                .isBlocked(isBlocked)
                .q(q)
                .build(),
            PaginationCriteria.builder().page(page).size(size).sortBy(sortBy).sort(sort)
                .columns(SORT_COLUMNS).build()
        );
        return new UsersPaginationResponse(users,
            users.stream().map(UserResponse::convert).toList());
    }

    @PostMapping
    @Operation(summary = "Create User Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "Create User",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Location", description = "Location of created user",
                schema = @Schema(type = "string"))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to user create", required = true)
        @RequestBody @Validated final CreateUserRequest request
    ) {
        if (userService.existsByEmail(request.getEmail())) {
            String message = messageSourceService.get("unique_email");
            log.error(message);
            throw new BadRequestException(message);
        }
        User user = userService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.convert(user));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show User Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Show User",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse show(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id
    ) {
        return UserResponse.convert(userService.findOneById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update User Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update User",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse update(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to user update", required = true)
        @RequestBody @Validated final UpdateUserRequest request
    ) {
        if (userService.existsByEmail(request.getEmail())) {
            String message = messageSourceService.get("email_already_using");
            log.error(message);
            throw new BadRequestException(message);
        }
        return UserResponse.convert(userService.update(id, request));
    }

    @PostMapping("/{id}/resend-activation")
    @Operation(summary = "Resend Activation Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Resend Activation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse resendActivation(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id
    ) {
        userService.resendEmailActivationById(id);
        return SuccessResponse.builder()
            .message(messageSourceService.get("activation_email_sent"))
            .build();
    }

    @PatchMapping(path = "/{id}/avatar", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Update Avatar Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = AvatarResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AvatarResponse avatar(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to avatar update", required = true)
        @ModelAttribute @Validated final UpdateAvatarRequest request
    ) {
        User user = userService.updateAvatar(id, request);
        return AvatarResponse.builder().avatar(user.getAvatar()).build();
    }

    @DeleteMapping("/{id}/avatar")
    @Operation(summary = "Delete Avatar Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Avatar not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> avatar(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id
    ) {
        userService.deleteAvatar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete User Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete User",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "User ID", required = true)
        @PathVariable("id") final String id
    ) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
