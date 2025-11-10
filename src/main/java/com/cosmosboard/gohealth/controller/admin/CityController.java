package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.city.CreateCityRequest;
import com.cosmosboard.gohealth.dto.request.city.UpdateCityRequest;
import com.cosmosboard.gohealth.dto.response.city.CitiesPaginationResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.specification.criteria.CityCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.CityService;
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
import java.util.stream.Collectors;

@RestController("AdminCityController")
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/admin/cities")
@Tag(name = "Admin - Cities", description = "Admin - Cities API")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class CityController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "name", "code", "createdAt", "updatedAt"};

    private final CityService cityService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "City List Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Cities List",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = CitiesPaginationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true)))
    })
    public CitiesPaginationResponse list(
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

        Page<City> cities = cityService.findAll(CityCriteria.builder().q(q).build(),
            PaginationCriteria.builder().page(page).size(size).sortBy(sortBy).sort(sort).columns(SORT_COLUMNS).build());

        return (new CitiesPaginationResponse(cities, cities.stream().map(CityResponse::convert)
            .collect(Collectors.toList())));
    }

    @PostMapping
    @Operation(summary = "Create City Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "Create City",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Location", description = "Location of created city",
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
    public ResponseEntity<CityResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to city create", required = true)
        @RequestBody @Validated final CreateCityRequest request
    ) {
        City city = cityService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CityResponse.convert(city, true));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show City Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Show City",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CityResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CityResponse show(
        @Parameter(name = "id", description = "City ID", required = true)
        @PathVariable("id") final String id
    ) {
        return CityResponse.convert(cityService.findOneById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update City Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update City",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CityResponse.class))),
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
    public CityResponse update(
        @Parameter(name = "id", description = "City ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to city update", required = true)
        @RequestBody @Validated final UpdateCityRequest request
    ) {
        return CityResponse.convert(cityService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete City Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete City",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "City ID", required = true)
        @PathVariable("id") final String id
    ) {
        cityService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
