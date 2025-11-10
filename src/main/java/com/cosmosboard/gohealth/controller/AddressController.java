package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.address.CreateAddressRequest;
import com.cosmosboard.gohealth.dto.request.address.UpdateAddressRequest;
import com.cosmosboard.gohealth.dto.response.address.AddressResponse;
import com.cosmosboard.gohealth.dto.response.address.AddressesPaginationResponse;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.AddressCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.AddressService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import javax.validation.constraints.Pattern;
import java.net.URI;
import java.util.Arrays;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/addresses")
@Tag(name = "Address", description = "Address API")
@SecurityRequirement(name = "bearerAuth")
public class AddressController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "name", "address", "createdAt", "updatedAt"};

    private final UserService userService;

    private final AddressService addressService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "Addresses Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = AddressesPaginationResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressesPaginationResponse list(
        @Parameter(name = "cityId", description = "City ID", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final String cityId,
        @Parameter(name = "districtId", description = "District ID", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final String districtId,
        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,
        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) final Integer page,
        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) final Integer size,
        @Parameter(name = "sortBy", description = "Sort by column", example = "createdAt")
        @RequestParam(defaultValue = "createdAt", required = false) final String sortBy,
        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string",
            allowableValues = {"asc", "desc"}))
        @RequestParam(defaultValue = "asc", required = false) @Pattern(regexp = "asc|desc") final String sort
    ) {
        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            String message = messageSourceService.get("invalid_sort_column");
            log.error(message);
            throw new BadRequestException(message);
        }

        Page<Address> addresses = addressService.findAll(
            AddressCriteria.builder()
                .userId(getUser().getId())
                .cityId(cityId)
                .districtId(districtId)
                .q(q)
                .build(),
            PaginationCriteria.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sort(sort)
                .columns(SORT_COLUMNS)
                .build()
        );

        return new AddressesPaginationResponse(addresses,
            addresses.stream().map(address -> AddressResponse.convert(address, true))
                .toList());
    }

    @PostMapping
    @Operation(summary = "Create Address Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "created operation",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Location", description = "Location of created address",
                schema = @Schema(type = "string"))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<URI> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create address", required = true)
        @RequestBody @Validated final CreateAddressRequest request
    ) {
        Address address = addressService.create(getUser().getId(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
            .buildAndExpand(address.getId()).toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Address Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = AddressResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressResponse show(
        @Parameter(name = "id", description = "Address ID", required = true)
        @PathVariable("id") final String id
    ) {
        return AddressResponse.convert(addressService.findOneByIdAndUserId(id, getUser().getId()),
            true);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Address Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "successful operation",
            content = @Content(schema = @Schema(implementation = AddressResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressResponse update(
        @Parameter(name = "id", description = "Address ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to update address", required = true)
        @RequestBody @Validated final UpdateAddressRequest request
    ) {
        return AddressResponse.convert(addressService.update(id, getUser().getId(), request), true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Update Address Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "successful operation",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Address ID", required = true)
        @PathVariable("id") final String id
    ) {
        addressService.deleteByUserId(id, getUser().getId());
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
