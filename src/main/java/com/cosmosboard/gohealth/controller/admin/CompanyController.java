package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.company.CompanyOperationRequest;
import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyPaginationResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.CompanyCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import com.cosmosboard.gohealth.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.constraints.Pattern;
import java.util.Arrays;
import java.util.List;

// TODO: invite employee to company who does not have any company
@RestController(value = "AdminCompanyController")
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/admin/companies")
@Tag(name = "Admin - Company", description = "Admin - Company API")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class CompanyController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "name", "description", "tax_office"};

    private final UserService userService;

    private final CompanyService companyService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = CompanyPaginationResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CompanyPaginationResponse list(
        @Parameter(name = "employees", description = "employees IDs", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final List<String> employees,
        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,
        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) final Integer page,
        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) final Integer size,
        @Parameter(name = "sortBy", description = "Sort by column", example = "name")
        @RequestParam(defaultValue = "name", required = false) final String sortBy,
        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string", allowableValues = {"asc", "desc"}, defaultValue = "desc"))
        @RequestParam(defaultValue = "desc", required = false) @Pattern(regexp = "asc|desc") final String sort
    ) {
        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            String invalidSortColumn = messageSourceService.get("invalid_sort_column");
            log.error(invalidSortColumn);
            throw new BadRequestException(invalidSortColumn);
        }

        if (employees != null && !employees.isEmpty()) {
            employees.forEach(employeesId -> {
                try {
                    userService.findOneById(employeesId);
                } catch (NotFoundException e) {
                    String invalidEmployee = messageSourceService.get("invalid_employee");
                    log.error(invalidEmployee);
                    throw new BadRequestException(invalidEmployee);
                }
            });
        }

        Page<Company> companies = companyService.findAll(
            CompanyCriteria.builder()
                    .employees(employees)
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

        return (new CompanyPaginationResponse(companies,
                companies.stream().map(company -> CompanyResponse.convert(company, true))
                .toList()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = CompanyResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CompanyResponse show(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id
    ) {
        return CompanyResponse.convert(companyService.findOneById(id), true);
    }

    @PostMapping
    @Operation(summary = "Create Company Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "Company created",
            content = @Content(schema = @Schema(implementation = CompanyResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation error",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CompanyResponse> createCompany(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create company", required = true)
        @RequestBody @Validated final CreateCompanyRequest request
    ) {
        Company company = companyService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CompanyResponse.convert(company, true));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Status Of Company Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = CompanyResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CompanyResponse updateStatus(
        @Parameter(name = "id", description = "Company ID", required = true) @PathVariable("id") final String id,
        @Parameter(name = "status", description = "Statuses", example = "WAITING|APPROVED|REJECTED")
        @Pattern(regexp = "WAITING|APPROVED|REJECTED") @RequestParam(required = false) final String status
    ) {
        Company oneById = companyService.findOneById(id);
        oneById.setStatus(AppConstants.CompanyStatusEnum.valueOf(status));
        oneById = companyService.save(oneById);
        return CompanyResponse.convert(oneById, true);
    }

    @PutMapping("/user-to-company")
    @Operation(summary = "Perform Company Operations Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Operation successful",
            content = @Content(schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public UserResponse companyOperation(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to operation company", required = true)
            @RequestBody final CompanyOperationRequest request) {
        AppConstants.CompanyOperationEnum operationEnum = AppConstants.CompanyOperationEnum.getByName(request.getOperation().toUpperCase());
        boolean isOwner = request.isOwner();
        User user = userService.findOneById(request.getUserId());
        Company company = companyService.findOneById(request.getCompanyId());
        return UserResponse.convert(switch (operationEnum) {
            case ASSIGN -> userService.assignUserToCompany(user, company, isOwner);
            case UNASSIGN -> userService.unAssignUserFromCompany(user, company);
            case UPDATE -> userService.updateUserOwnerStatus(user, company, isOwner);
        });
    }
}
