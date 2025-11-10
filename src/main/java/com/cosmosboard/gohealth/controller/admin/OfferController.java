package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.offer.UpdateOfferRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferPaginationResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.specification.criteria.OfferCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.CompanyService;
import com.cosmosboard.gohealth.service.DemandService;
import com.cosmosboard.gohealth.service.EmailService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import com.cosmosboard.gohealth.service.OfferService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.constraints.Pattern;
import java.util.Arrays;
import java.util.List;

@RestController("AdminOfferController")
@RequestMapping("/v1/admin/offers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Offers", description = "Admin - Offers API")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class OfferController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"price", "transactionAt", "createdAt", "cancelAt"};

    private final OfferService offerService;

    private final CompanyService companyService;

    private final MessageSourceService messageSourceService;

    private final DemandService demandService;

    private final UserService userService;

    private final EmailService emailService;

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

        @Parameter(name = "companyId", description = "company ID", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final String companyId,

        @Parameter(name = "statuses", description = "Statuses", example = "ACCEPTED")
        @RequestParam(required = false) final List<AppConstants.OfferStatusEnum> statuses,

        @Parameter(name = "categoryIds", description = "Category IDs", example = "a7b7ff96-22f1-42a4-90fb-c5eb32f55223")
        @RequestParam(required = false) final List<String> categoryIds,

        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,

        @Parameter(name = "price", description = "Price", example = "123")
        @RequestParam(required = false) final Double price,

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
        if (demandId != null) demandService.findOneById(demandId);
        if (companyId != null) companyService.findOneById(companyId);
        Page<Offer> offers = offerService.findAll(
                OfferCriteria.builder()
                        .demandId(demandId)
                        .companyId(companyId)
                        .categoryIds(categoryIds)
                        .price(price)
                        .statuses(statuses)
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
        @Parameter(name = "id", description = "Offer ID", required = true) @PathVariable("id") final String id
    ) {
        return OfferResponse.convert(offerService.findOneById(id), true);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Offer Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update Offer",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = OfferResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public OfferResponse update(
        @Parameter(name = "id", description = "Offer ID", required = true)
        @PathVariable final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to offer update", required = true)
        @RequestBody @Validated final UpdateOfferRequest request
    ) {
        Offer updatedOffer = offerService.update(id, request, userService.getUser());

        if (updatedOffer.getStatus() == AppConstants.OfferStatusEnum.ACCEPTED) {
            emailService.sendOfferAcceptedEmail(updatedOffer);
        }

        return OfferResponse.convert(updatedOffer);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Offer Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete Offer",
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
        offerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}