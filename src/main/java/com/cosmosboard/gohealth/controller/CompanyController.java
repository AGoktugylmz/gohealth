package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.annotation.UUID;
import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.company.UpdateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.location.CreateLocationRequest;
import com.cosmosboard.gohealth.dto.request.location.UpdateLocationRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.location.LocationResponse;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.security.Authorize;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.EmployeeService;
import com.cosmosboard.gohealth.service.LocationService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Objects;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/companies")
@Tag(name = "Company", description = "Company API")
@SecurityRequirement(name = "bearerAuth")
public class CompanyController extends BaseController {

    private final UserService userService;

    private final EmployeeService employeeService;

    private final CompanyService companyService;

    private final MessageSourceService messageSourceService;

    private final LocationService locationService;


    @PostMapping
    @Authorize(roles = {"CONSULTANT"}, isOwer = false)
    @Operation(summary = "Create Company Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "created operation",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CompanyResponse> createCompany(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create company", required = true)
        @RequestBody @Validated final CreateCompanyRequest request
    ) {
        User user = getUser();
        try {
            Employee employeeOptional = employeeService.findByUserAndIsOwner(user, true);
            log.error("This user: {} already has a company: {}", user.getId(), employeeOptional.getCompany().getId());
            String msg = messageSourceService.get("company_operation_not_allowed_with_multiple_owner_role");
            log.error(msg);
            throw new AccessDeniedException(msg);
        } catch (NotFoundException exception) {
            log.info("This user: {} does not have any company with owner role", user.getId());
        }
        Company company = companyService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.convert(company, true));
    }

    @GetMapping("/{id}")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Get Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CompanyResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CompanyResponse getCompany(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id
    ) {
        validateCompanyAndUser(id);
        return CompanyResponse.convert(companyService.findOneById(id), true);
    }

    @PatchMapping("/{id}")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Create Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CompanyResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CompanyResponse updateCompany(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create company", required = true)
        @RequestBody @Validated final UpdateCompanyRequest request
    ) {
        validateUserIsOwnerOfCompany(id);
        Company update = companyService.update(id, request);
        return CompanyResponse.convert(update, true);
    }

    @GetMapping("/{id}/locations")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Create Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<LocationResponse> getLocations(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id
    ) {
        validateCompanyAndUser(id);
        Company oneById = companyService.findOneById(id);
        return oneById.getLocations()
                .stream()
                .map(LocationResponse::convert)
                .toList();
    }

    @PostMapping("/{id}/locations")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Create Location Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LocationResponse> createLocation(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create location for company", required = true)
        @RequestBody @Validated final CreateLocationRequest request
    ) {
        validateUserIsOwnerOfCompany(id);
        Company oneById = companyService.findOneById(id);
        Location locationFromDto = locationService.createLocationFromDto(request, oneById);
        locationFromDto = locationService.save(locationFromDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(LocationResponse.convert(locationFromDto, false));
    }

    @PatchMapping("/{id}/locations/{locationId}")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Update Location Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public LocationResponse updateLocation(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable final String id,
        @Parameter(name = "locationId", description = "Location ID", required = true) @PathVariable @UUID final String locationId,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create location for company", required = true)
        @RequestBody @Validated final UpdateLocationRequest request
    ) {
        validateUserIsOwnerOfCompany(id);
        Company oneById = companyService.findOneById(id);
        Location locationById = locationService.findOneById(locationId);
        if (oneById.getLocations().stream().noneMatch(l -> Objects.equals(l, locationById))) {
            String locationNotFound = messageSourceService.get("location_does_not_belong_company",
                    new String[] {locationId, id});
            log.error(locationNotFound);
            throw new BadRequestException(locationNotFound);
        }
        Location locationFromDto = locationService.updateLocationFromDto(request, locationById);
        locationFromDto = locationService.save(locationFromDto);
        return LocationResponse.convert(locationFromDto, false);
    }

    @DeleteMapping("/{id}/locations/{locationId}")
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    @Operation(summary = "Create Company Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "successful operation"),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LocationResponse> deleteLocation(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable final String id,
        @Parameter(name = "locationId", description = "Location ID", required = true) @PathVariable @UUID final String locationId
    ) {
        validateUserIsOwnerOfCompany(id);
        Company oneById = companyService.findOneById(id);
        Location locationById = locationService.findOneById(locationId);
        if (oneById.getLocations().stream().noneMatch(l -> Objects.equals(l, locationById))) {
            String locationNotFound = messageSourceService.get("location_does_not_belong_company",
                    new String[] {locationId, id});
            log.error(locationNotFound);
            throw new BadRequestException(locationNotFound);
        }
        locationService.deleteById(locationId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get current user
     * @return User entity retrieved from db
     */
    private User getUser() {
        return userService.getUser();
    }

    /**
     * Validates whether the specified user belongs to the specified company or not.
     *
     * @param companyId Company identifier
     * @throws BadRequestException Thrown when the user does not belong to the company
     */
    private void validateCompanyAndUser(String companyId) {
        User user = getUser();
        Company companyById = companyService.findOneById(companyId);
        List<Employee> employeeList = employeeService.findAllByUser(user);
        if (employeeList.stream().noneMatch(e -> Objects.equals(e.getCompany().getId(), companyById.getId()))) {
            String msg = messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()});
            log.error(msg);
            throw new BadRequestException(msg);
        }
    }

    /**
     * Validates whether the specified user is the owner of the specified company or not.
     *
     * @param companyId Company identifier
     * @throws BadRequestException Thrown when the user is not the owner of the company
     */
    private void validateUserIsOwnerOfCompany(String companyId) {
        User user = getUser();
        Employee employee = employeeService.findByUserAndIsOwner(user, true);
        if (!Objects.equals(employee.getCompany().getId(), companyId)) {
            String msg = messageSourceService.get("company_does_not_belong_user", new String[]{companyId, user.getId()});
            log.error(msg);
            throw new BadRequestException(msg);
        }
    }
}