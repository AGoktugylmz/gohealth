package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.request.demand.CreateDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.dto.request.offer.ConfirmOfferRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandPaginationResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferPaginationResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.security.Authorize;
import com.cosmosboard.gohealth.service.AddressService;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.DemandService;
import com.cosmosboard.gohealth.service.EmailService;
import com.cosmosboard.gohealth.service.LocationService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.OfferService;
import com.cosmosboard.gohealth.service.UserService;
import com.cosmosboard.gohealth.service.WebSocketCacheService;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/demands")
@Tag(name = "Demand", description = "Demand API")
@SecurityRequirement(name = "bearerAuth")
public class DemandController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "title", "content", "beginDate", "endDate", "createdAt", "updatedAt"};

    private final UserService userService;

    private final DemandService demandService;

    private final CategoryService categoryService;

    private final AddressService addressService;

    private final MessageSourceService messageSourceService;

    private final OfferService offerService;

    private final LocationService locationService;

    private final EmailService emailService;

    private final WebSocketCacheService webSocketCacheService;

    private final CompanyService companyService;

    @GetMapping
    @Operation(summary = "Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DemandPaginationResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DemandPaginationResponse list(
        @Parameter(name = "userId", description = "User ID", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) String userId,

        @Parameter(name = "locationId", description = "Location IDs", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) List<String> locationIds,

        @Parameter(name = "addressId", description = "Address IDs", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) List<String> addressIds,

        @Parameter(name = "categoryIds", description = "Category IDs", example = "3d3c2604-ff5d-417a-b0f4-757b0d4c2554")
        @RequestParam(required = false) List<String> categoryIds,

        @Parameter(name = "beginDate", description = "Begin date", example = "2022-10-25T19:30")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beginDate,

        @Parameter(name = "endDate", description = "End date", example = "2022-10-25T20:30")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,

        @Parameter(name = "createdAtStart", description = "Created date start", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAtStart,

        @Parameter(name = "createdAtEnd", description = "Created date end", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdAtEnd,

        @Parameter(name = "statuses", description = "Statuses", example = "WAITING,APPROVED")
        @RequestParam(required = false) List<String> statuses,

        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) String q,

        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) Integer page,

        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) Integer size,

        @Parameter(name = "sortBy", description = "Sort by column", example = "createdAt")
        @RequestParam(defaultValue = "createdAt", required = false) String sortBy,

        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string",
            allowableValues = {"asc", "desc"}, defaultValue = "desc"))
        @RequestParam(defaultValue = "desc", required = false) @Pattern(regexp = "asc|desc") String sort
    ) {
        User logInUser = getUser();
        List<Employee> employees = logInUser.getEmployees();
        List<String> companyIds = employees.stream()
                .map(Employee::getCompany)
                .map(Company::getId)
                .toList();

        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            String message = messageSourceService.get("invalid_sort_column");
            log.error(message);
            throw new BadRequestException(message);
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            categoryIds.forEach(categoryService::findOneByIdAndActive);
        }

        if (userId != null) {
            User user = getUserById(userId);
            userId = user.getId();
            if (addressIds != null && !addressIds.isEmpty()) {
                String finalUserId = userId;
                addressIds.forEach(addressId -> addressService.findOneByIdAndUserId(addressId, finalUserId));
            }
        } else if (addressIds != null && !addressIds.isEmpty()) {
            addressIds.forEach(addressService::findOneById);
        }

        if (locationIds != null && !locationIds.isEmpty()) {
            locationIds.forEach(locationService::findOneById);
        }

        Page<Demand> demands = demandService.findAll(
                DemandCriteria.builder()
                        .userId(userId)
                        .locationIds(locationIds)
                        .addressIds(addressIds)
                        .categoryIds(categoryIds)
                        .beginDate(beginDate)
                        .createdAtStart(createdAtStart)
                        .createdAtEnd(createdAtEnd)
                        .endDate(endDate)
                        .statuses(statuses != null ? statuses.stream().map(AppConstants.DemandStatusEnum::getByName).toList() : null)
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
        return createResponseWithOffers(demands, companyIds);
    }

    @PostMapping
    @Operation(summary = "Create Demand Endpoint", responses = {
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
    @Authorize(roles = {"USER"})
    public ResponseEntity<DemandResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to create demand", required = true)
        @RequestBody @Validated final CreateDemandRequest request
    ) {
        Demand demand = demandService.create(getUser().getId(), request);
        emailService.sendDemandConfirmEmail(demand);
        webSocketCacheService.sendNotificationDemandCreated(demand);
        List<Company> companiesInSameCity = companyService.findAllByCity(demand.getAddress().getCity());

        Category demandCategory = demand.getCategory();
        List<Company> companiesInSameCityAndCategory = companiesInSameCity.stream()
                .filter(company -> company.getCategories().contains(demandCategory))
                .toList();

        emailService.sendDemandCreatedNotificationToRelatedCompanies(demand, companiesInSameCityAndCategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(DemandResponse.convert(demand, true));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DemandResponse show(
        @Parameter(name = "id", description = "Demand ID", required = true) @PathVariable("id") final String id
    ) {
        return DemandResponse.convert(demandService.findOneById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update Demand",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"USER"})
    public DemandResponse update(
        @Parameter(name = "id", description = "Demand ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to demand update", required = true)
        @RequestBody @Validated final UpdateDemandRequest request
    ) {
        checkUserAndDemandRelationAndGet(id);
        return DemandResponse.convert(demandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Demand Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete Demand"),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"USER"})
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Demand ID", required = true)
        @PathVariable("id") final String id
    ) {
        Demand demandById = checkUserAndDemandRelationAndGet(id);
        demandService.delete(demandById);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{demandID}/offers")
    @Operation(summary = "Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = OfferPaginationResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"USER"})
    public List<OfferResponse> listOffersOfDemand(
        @Parameter(name = "demandID", description = "Demand ID", required = true)
        @PathVariable("demandID") final String demandID
    ) {
        Demand demandById = demandService.findOneByIdAndUserId(demandID, getUser().getId());
        return demandById.getOffers().stream()
                .map(offer -> OfferResponse.convert(offer, false)).toList();
    }

    @PatchMapping("/{demandID}/{offerId}/confirmation")
    @Operation(summary = "Confirmation Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Confirm Offer",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"USER"})
    public OfferResponse confirm(
        @Parameter(name = "demandID", description = "Demand ID", required = true) @PathVariable("demandID") final String demandID,
        @Parameter(name = "offerId", description = "Offer ID", required = true) @PathVariable("offerId") final String offerId,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to offer confirm", required = true)
        @RequestBody @Validated final ConfirmOfferRequest request
    ) {
        Demand demandById = demandService.findOneByIdAndUserId(demandID, getUser().getId());
        List<Offer> offers = demandById.getOffers();
        if (offers.stream().noneMatch(o -> Objects.equals(o.getId(), offerId))) {
            String message = messageSourceService.get("offer_does_not_belong_demand", new String[]{offerId, demandID});
            log.error(message);
            throw new BadRequestException(message);
        }
        validateDemandOffersWithNotAcceptedOrNotFinished(demandById);
        Offer confirm = offerService.acceptOrReject(offerId, request);
        if (AppConstants.OfferStatusEnum.ACCEPTED.equals(confirm.getStatus())) {
            offers.stream()
                    .filter(offer -> !Objects.equals(offer.getId(), confirm.getId()))
                    .forEach(offer -> offer.setStatus(AppConstants.OfferStatusEnum.REJECTED));
            demandService.save(demandById);
            emailService.sendOfferAcceptedEmail(confirm);
            webSocketCacheService.sendNotificationToEmployees(confirm);
        }
        if (AppConstants.OfferStatusEnum.REJECTED.equals(confirm.getStatus())) {
            emailService.sendOfferRejectedEmail(confirm);
        }
        return OfferResponse.convert(confirm);
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Complete Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Complete Demand", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Authorize(roles = {"USER"})
    public ResponseEntity<Void> complete(
        @Parameter(name = "id", description = "Demand ID", required = true) @PathVariable("id") final String id
    ) {
        User user = getUser();
        Demand demandById = demandService.findOneByIdAndUserId(id, user.getId());
        if (demandById.getStatus() != AppConstants.DemandStatusEnum.APPROVED) {
            String message = messageSourceService.get("cannot_complete_demand_without_accept_any_offer");
            log.error(message);
            throw new BadRequestException(message);
        }

        if (demandById.getOffers().stream().anyMatch(o -> o.getStatus().equals(AppConstants.OfferStatusEnum.FINISHED))) {
            String message = messageSourceService.get("already_finished_offer_for_this_demand");
            log.error(message);
            throw new BadRequestException(message);
        }

        List<Offer> offers = demandById.getOffers().stream()
                .filter(o -> o.getStatus().equals(AppConstants.OfferStatusEnum.ACCEPTED))
                .toList();
        if (offers.isEmpty()) {
            String message = messageSourceService.get("There_is_no_accepted_offer");
            log.error(message);
            throw new BadRequestException(message);
        }
        if (offers.size() > 1) {
            String message = messageSourceService.get("more_than_one_accepted_offer_ask_admin");
            log.error(message);
            throw new BadRequestException(message);
        }
        offers.get(0).setStatus(AppConstants.OfferStatusEnum.FINISHED);
        offerService.save(offers.get(0));
        demandById.setStatus(AppConstants.DemandStatusEnum.FINISHED);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Cancel Demand and get response",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DemandResponse cancelDemand(
        @Parameter(name = "id", description = "Demand ID", required = true) @PathVariable("id") final String id
    ) {
        User user = getUser();

        Demand demandById = demandService.findOneByIdAndUserId(id, user.getId());
        if (demandById.getStatus() != AppConstants.DemandStatusEnum.APPROVED) {
            String message = messageSourceService.get("cannot_send_cancel_request_to_non_approved_demand");
            log.error(message);
            throw new BadRequestException(message);
        }

        if (demandById.getOffers().stream().anyMatch(o -> o.getStatus().equals(AppConstants.OfferStatusEnum.FINISHED))) {
            String message = messageSourceService.get("already_finished_offer_for_this_demand");
            log.error(message);
            throw new BadRequestException(message);
        }
        demandById.setStatus(AppConstants.DemandStatusEnum.CANCELLED_REQUESTED);
        for (Offer offer: demandById.getOffers()) {
            if (offer.getStatus() != AppConstants.OfferStatusEnum.ACCEPTED) {
                offer.setStatus(AppConstants.OfferStatusEnum.CANCELLED);
                offerService.save(offer);
            }
        }
        demandById = demandService.save(demandById);
        return DemandResponse.convert(demandById);
    }

    /**
     * Retrieve Demand from db and check whether it belongs to jwt user or not
     * @param id Demand id
     * @return Demand entity
     */
    private Demand checkUserAndDemandRelationAndGet(String id) {
        User user = getUser();
        Demand demandById = demandService.findOneByIdAndUserId(id, user.getId());
        checkDemandIsValidForAction(demandById);
        return demandById;
    }

    /**
     * Check demand status if there is already an offer with specific status
     * @throws BadRequestException if status is ACCEPTED or FINISHED
     * @param demandById Demand entity
     */
    private void checkDemandIsValidForAction(Demand demandById) {
        if (demandById.getStatus().equals(AppConstants.DemandStatusEnum.APPROVED)) {
            String message = messageSourceService.get("cannot_update_demand_delete_it_first", new String[]{demandById.getId()});
            log.error(message);
            throw new BadRequestException(message);
        }
        validateDemandOffersWithNotAcceptedOrNotFinished(demandById);
    }

    /**
     * Validate status of offers by ACCEPTED or FINISHED
     * @param demand Demand entity
     * @throws BadRequestException if status is ACCEPTED or FINISHED
     */
    private void validateDemandOffersWithNotAcceptedOrNotFinished(Demand demand) {
        demand.getOffers()
                .forEach(offer -> {
                    if (offer.getStatus().equals(AppConstants.OfferStatusEnum.ACCEPTED)){
                        String message = messageSourceService.get("cannot_update_demand_because_offer_not_valid",
                                new String[]{demand.getId(), AppConstants.OfferStatusEnum.ACCEPTED.name()});
                        log.error(message);
                        throw new BadRequestException(message);
                    } else if (offer.getStatus().equals(AppConstants.OfferStatusEnum.FINISHED)) {
                        String message = messageSourceService.get("cannot_update_demand_because_offer_finished",
                                new String[]{demand.getId(), AppConstants.OfferStatusEnum.FINISHED.name()});
                        log.error(message);
                        throw new BadRequestException(message);
                    }
                });
    }

    /**
     * Creates a DemandPaginationResponse with offers filtered based on the provided company IDs.
     *
     * @param demands     Page of demands
     * @param companyIds  List of company IDs to filter offers
     * @return DemandPaginationResponse containing demands and filtered offers
     */
    private DemandPaginationResponse createResponseWithOffers(Page<Demand> demands, List<String> companyIds) {
        return new DemandPaginationResponse(
                demands,
                demands.stream().map(demand -> {
                    DemandResponse demandResponse = DemandResponse.convert(demand);
                    List<Offer> matchingOffers = demand.getOffers().stream()
                            .filter(offer -> companyIds.contains(offer.getCompany().getId()))
                            .toList();
                    if (!matchingOffers.isEmpty()) {
                        List<OfferResponse> offerResponses = matchingOffers.stream()
                                .map(offer -> {
                                    OfferResponse offerResponse = OfferResponse.convert(offer);
                                    offerResponse.setDemand(null);
                                    offerResponse.setUpdatedBy(null);
                                    offerResponse.getCompany().setEmployees(null);
                                    return offerResponse;
                                })
                                .toList();

                        demandResponse.setOffers(offerResponses);
                    }
                    return demandResponse;
                }).toList()
        );
    }

    /**
     * Get current user
     * @return User entity retrieved from db
     */
    private User getUser() {
        return userService.getUser();
    }

    /**
     * Get user by id
     * @return User entity retrieved from db
     */
    private User getUserById(String id) {
        return userService.findOneById(id);
    }
}