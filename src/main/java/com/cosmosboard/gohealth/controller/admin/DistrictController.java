package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.district.CreateDistrictRequest;
import com.cosmosboard.gohealth.dto.request.district.UpdateDistrictRequest;
import com.cosmosboard.gohealth.dto.response.district.DistrictResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictsPaginationResponse;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.specification.criteria.DistrictCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.DistrictService;
import com.cosmosboard.gohealth.service.MessageSourceService;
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
import org.springframework.http.HttpStatus;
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
import javax.validation.constraints.Pattern;
import java.util.Arrays;

@RestController("AdminDistrictController")
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/admin/districts")
@Tag(name = "Admin - Districts", description = "Admin - Districts API")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class DistrictController extends BaseController {
    private final String[] SORT_COLUMNS = new String[]{"id", "name", "code", "createdAt", "updatedAt"};

    private final DistrictService districtService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "District List Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Districts List",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DistrictsPaginationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true)))
    })
    public DistrictsPaginationResponse list(
        @Parameter(name = "cityId", description = "City ID", example = "f49877c3-bea9-4b7b-8028-6054eee2f357")
        @RequestParam(required = false) final String cityId,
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

        Page<District> districts = districtService.findAll(DistrictCriteria.builder().cityId(cityId).q(q).build(),
            PaginationCriteria.builder().page(page).size(size).sortBy(sortBy).sort(sort).columns(SORT_COLUMNS).build());

        return new DistrictsPaginationResponse(districts, districts.stream()
            .map(DistrictResponse::convert).toList());
    }

    @PostMapping
    @Operation(summary = "Create District Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "Create District",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Location", description = "Location of created district",
                schema = @Schema(type = "string"))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DistrictResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to district create", required = true)
        @RequestBody @Validated final CreateDistrictRequest request
    ) {
        District district = districtService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(DistrictResponse.convert(district, false));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show District Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Show District",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DistrictResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DistrictResponse show(
        @Parameter(name = "id", description = "District ID", required = true)
        @PathVariable("id") final String id
    ) {
        return DistrictResponse.convert(districtService.findOneById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update District Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update District",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DistrictResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DistrictResponse update(
        @Parameter(name = "id", description = "District ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to district update", required = true)
        @RequestBody @Validated final UpdateDistrictRequest request
    ) {
        return DistrictResponse.convert(districtService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete District Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete District",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "District ID", required = true)
        @PathVariable("id") final String id
    ) {
        districtService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
