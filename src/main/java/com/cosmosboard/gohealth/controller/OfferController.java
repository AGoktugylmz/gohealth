package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.offer.AssignOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CancelOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CreateOfferRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferPaginationResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatisticsResponse;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.OfferCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.security.Authorize;
import com.cosmosboard.gohealth.service.EmployeeService;
import com.cosmosboard.gohealth.service.OfferService;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.UserService;
import com.cosmosboard.gohealth.service.DemandService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/offers")
@Tag(name = "Offer", description = "Offer API")
@Authorize(roles = {"CONSULTANT"})
@SecurityRequirement(name = "bearerAuth")
@Validated
public class OfferController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"price", "transactionAt", "createdAt", "cancelAt"};

    private static final String USER_NOT_AUTHORIZED_FOR_OFFER = "user_not_authorized_for_offer";

    private final OfferService offerService;

    private final CompanyService companyService;

    private final MessageSourceService messageSourceService;

    private final UserService userService;

    private final DemandService demandService;

    private final EmployeeService employeeService;

    @GetMapping
    @Operation(summary = "List Offers Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = OfferPaginationResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public OfferPaginationResponse list(
        @Parameter(name = "demandId", description = "Demand ID", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final String demandId,

        @Parameter(name = "statuses", description = "Statuses", example = "ACCEPTED")
        @RequestParam(required = false) final List<AppConstants.OfferStatusEnum> statuses,

        @Parameter(name = "categoryIds", description = "Category IDs", example = "a7b7ff96-22f1-42a4-90fb-c5eb32f55223")
        @RequestParam(required = false) final List<String> categoryIds,

        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,

        @Parameter(name = "price", description = "Price", example = "123")
        @RequestParam(required = false) final Double price,

        @Parameter(name = "employee", description = "employee", example = "lorem")
        @RequestParam(required = false) final String employee,

        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) final Integer page,

        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) final Integer size,

        @Parameter(name = "sortBy", description = "Sort by column", example = "createdAt")
        @RequestParam(defaultValue = "createdAt", required = false) final String sortBy,

        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string",
            allowableValues = {"asc", "desc"}, defaultValue = "desc"))
        @RequestParam(defaultValue = "desc", required = false) @Pattern(regexp = "asc|desc") final String sort
    ) {
        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            log.error("Invalid Sort Column: {}, should be one of: {}", sortBy, SORT_COLUMNS);
            throw new BadRequestException(messageSourceService.get("invalid_sort_column"));
        }
        User user = getUser();
        String companyId = user.getEmployees().stream()
                .filter(Employee::isOwner)
                .findFirst()
                .map(Employee::getCompany)
                .map(Company::getId)
                .orElse(null);
        if (demandId != null) demandService.findOneById(demandId);
        if (companyId != null) companyService.findOneById(companyId);
        Page<Offer> offers = offerService.findAll(
                OfferCriteria.builder()
                        .userId(getUser().getId())
                        .demandId(demandId)
                        .companyId(companyId)
                        .categoryIds(categoryIds)
                        .price(price)
                        .statuses(statuses)
                        .employee(employee)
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
        return new OfferPaginationResponse(offers,
                offers.stream().map(offer -> OfferResponse.convert(offer, true))
                .toList());
    }

    @PostMapping
    @Operation(summary = "Create Offer Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "created operation",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Offer", description = "Offer created",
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
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    public ResponseEntity<OfferResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create offer", required = true)
        @RequestBody @Validated final CreateOfferRequest request
    ) throws BadRequestException {
        User user = getUser();
        Employee employee = employeeService.findByUserAndIsOwner(user, true);
        // Company id nin DataBase de olup olmadığına bakmıyoruz
        if (!employee.getCompany().getId().equals(request.getCompanyId())) {
            String message = messageSourceService.get("does_not_match_employee_company_id_expected_id");
            log.error(message);
            throw new BadRequestException(message);
        }
        Demand demand = offerService.findDemandOneById(request.getDemandId());
        if (demand.getStatus()!= AppConstants.DemandStatusEnum.APPROVED) {
            String message = messageSourceService.get("offer_not_accepted_for_demand_status_not_approved", new String[]{demand.getStatus().name()});
            log.error(message);
            throw new BadRequestException(message);
        }
        if (demand.getOffers().stream().anyMatch(o -> AppConstants.OfferStatusEnum.ACCEPTED.equals(o.getStatus()) ||
                AppConstants.OfferStatusEnum.FINISHED.equals(o.getStatus()))) {
            String message = messageSourceService.get("offer_not_created_for_one_already_accepted_or_finished");
            log.error(message);
            throw new BadRequestException(message);
        }
        Offer offer = offerService.create(request, demand);
        return ResponseEntity.status(HttpStatus.CREATED).body(OfferResponse.convert(offer, false));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public OfferResponse show(
        @Parameter(name = "id", description = "Offer ID", required = true)
        @PathVariable("id") final String id
    ) {
        User user = getUser();
        String companyId = user.getEmployees().stream()
                .filter(Employee::isOwner)
                .findFirst()
                .map(Employee::getCompany)
                .map(Company::getId)
                .orElse(null);
        Offer oneById = offerService.findOneById(id);
        if (oneById.getCompany().getEmployees().stream().noneMatch(e -> e.getUser() == user) || !Objects.equals(oneById.getCompany().getId(), companyId)) {
            String message = messageSourceService.get("user_not_authorized_for_offer", new String[]{user.getId(), id});
            log.error(message);
            throw new AccessDeniedException(message);
        }
        return OfferResponse.convert(oneById, true);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation"),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"CONSULTANT"}, isOwer = true)
    public ResponseEntity<Void> cancel(
        @Parameter(name = "id", description = "Offer ID", required = true) @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to cancel offer", required = true)
        @RequestBody @Validated final CancelOfferRequest request
    ) {
        User user = getUser();
        Offer offerById = offerService.findOneById(id);
        if (offerById.getCompany().getEmployees().stream().noneMatch(e -> e.getUser() == user)) {
            String message = messageSourceService.get(USER_NOT_AUTHORIZED_FOR_OFFER, new String[]{user.getId(), id});
            log.error(message);
            throw new AccessDeniedException(message);
        }
        if (offerById.getStatus().equals(AppConstants.OfferStatusEnum.CANCELLED)){
            String message = messageSourceService.get("offer_not_cancelled_again");
            log.error(message);
            throw new BadRequestException(message);
        }
        offerById.setStatus(AppConstants.OfferStatusEnum.CANCELLED);
        offerById.setCancelAt(LocalDateTime.now());
        offerById.setCancelMessage(request.getMessage());
        offerById = offerService.save(offerById);

        Demand demand = offerById.getDemand();
        if (AppConstants.DemandStatusEnum.CANCELLED_REQUESTED == demand.getStatus()) {
            demand.setStatus(AppConstants.DemandStatusEnum.CANCELLED);
            demandService.save(demand);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    @Operation(summary = "Statistics Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation"),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public OfferStatisticsResponse getOfferStatistics(
        @Parameter(name = "maxCategories", description = "maxCategories") @RequestParam(value = "maxCategories", defaultValue = "3") int maxCategories
    ) {
        User user = getUser();
        Optional<Employee> employeeOptional = user.getEmployees().stream()
                .filter(Employee::isOwner)
                .findFirst();

        if (employeeOptional.isEmpty()) {
            String message = messageSourceService.get("user_not_permission_see_statistics");
            log.error(message);
            throw new BadRequestException(message);
        }
        Company company = employeeOptional.get().getCompany();
        return offerService.calculateOfferStatistics(company, maxCategories);
    }

    @PatchMapping("/{offerId}")
    @Operation(summary = "Assign, Unassign, or Update Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation"),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public OfferResponse updateOffer(
        @Parameter(name = "offerId", description = "Offer ID", required = true) @PathVariable final String offerId,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to offer update", required = true)
        @RequestBody @Valid final AssignOfferRequest request
    ) {
        AppConstants.CompanyOperationEnum operationEnum = AppConstants.CompanyOperationEnum.getByName(request.getOperation().toUpperCase());
        User user = getUser();
        Offer offer = offerService.findOneById(offerId);
        return switch (operationEnum) {
            case ASSIGN -> offerService.assignOfferToEmployee(request, user, offer);
            case UNASSIGN -> offerService.unAssignToOffer(request, user, offer);
            case UPDATE -> offerService.updateToOffer(request, user, offer);
        };
    }

    /**
     * Get current user
     * @return User entity retrieved from db
     */
    private User getUser() {
        return userService.getUser();
    }
}