package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.demand.ConfirmDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandPaginationResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictsPaginationResponse;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.specification.criteria.DemandCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.service.AddressService;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.DemandService;
import com.cosmosboard.gohealth.service.EmailService;
import com.cosmosboard.gohealth.service.MessageSourceService;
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
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController("AdminDemandController")
@RequestMapping("/v1/admin/demands")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin - Demands", description = "Admin - Demands API")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class DemandController extends BaseController {
    private static final String[] SORT_COLUMNS = new String[]{"id", "title", "content", "createdAt", "updatedAt"};

    private final DemandService demandService;

    private final CategoryService categoryService;

    private final AddressService addressService;

    private final MessageSourceService messageSourceService;

    private final EmailService emailService;

    @GetMapping
    @Operation(summary = "Demands List Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Demands List",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = DistrictsPaginationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true)))
    })
    public DemandPaginationResponse list(
        @Parameter(name = "userId", description = "User ID", example = "f49877c3-bea9-4b7b-8028-6054eee2f357")
        @RequestParam(required = false) final String userId,
        @Parameter(name = "addressId", description = "Address IDs", example = "0ac365ea-af71-451e-9887-00a4cf94b271")
        @RequestParam(required = false) final List<String> addressIds,
        @Parameter(name = "categoryIds", description = "Category IDs", example = "3d3c2604-ff5d-417a-b0f4-757b0d4c2554")
        @RequestParam(required = false) final List<String> categoryIds,
        @Parameter(name = "beginDate", description = "Begin date", example = "2022-10-25T19:30")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime beginDate,
        @Parameter(name = "endDate", description = "End date", example = "2022-10-25T20:30")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime endDate,
        @Parameter(name = "createdAtStart", description = "Created date start", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime createdAtStart,
        @Parameter(name = "createdAtEnd", description = "Created date end", example = "2022-10-25T22:54:58")
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final LocalDateTime createdAtEnd,
        @Parameter(name = "statuses", description = "Statuses", example = "WAITING,APPROVED")
        @RequestParam(required = false) final List<String> statuses,
        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,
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
            String message = messageSourceService.get("invalid_sort_column");
            log.error(message);
            throw new BadRequestException(message);
        }

        if (addressIds != null && !addressIds.isEmpty()) {
            addressIds.forEach(addressId -> {
                try {
                    addressService.findOneByIdAndUserId(addressId, userId);
                } catch (NotFoundException e) {
                    String message = messageSourceService.get("invalid_address");
                    log.error(message);
                    throw new BadRequestException(message);
                }
            });
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            categoryIds.forEach(categoryId -> {
                try {
                    categoryService.findOneByIdAndActive(categoryId);
                } catch (NotFoundException e) {
                    String message = messageSourceService.get("invalid_category");
                    log.error(message);
                    throw new BadRequestException(message);
                }
            });
        }

        Page<Demand> demands = demandService.findAll(
            DemandCriteria.builder()
                .userId(userId)
                .addressIds(addressIds)
                .categoryIds(categoryIds)
                .beginDate(beginDate)
                .createdAtStart(createdAtStart)
                .createdAtEnd(createdAtEnd)
                .endDate(endDate)
                .statuses(statuses != null ? statuses.stream().map(AppConstants.DemandStatusEnum::getByName)
                    .toList() : null)
                .q(q)
                .build(),
            PaginationCriteria.builder().page(page).size(size).sortBy(sortBy).sort(sort).columns(SORT_COLUMNS).build());

        return new DemandPaginationResponse(demands, demands.stream()
            .map(DemandResponse::convert).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(schema = @Schema(implementation = DemandResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public DemandResponse show(
        @Parameter(name = "id", description = "Demand ID", required = true)
        @PathVariable("id") final String id
    ) {
        return DemandResponse.convert(demandService.findOneById(id), true);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update Demand",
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
    public DemandResponse update(
        @Parameter(name = "id", description = "Demand ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to demand update", required = true)
        @RequestBody @Validated final UpdateDemandRequest request
    ) {
        return DemandResponse.convert(demandService.update(id, request));
    }

    @PatchMapping("/{id}/confirmation")
    @Operation(summary = "Confirmation Demand Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Confirm Demand",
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
    public DemandResponse confirm(
        @Parameter(name = "id", description = "Demand ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to demand confirm", required = true)
        @RequestBody @Validated final ConfirmDemandRequest request
    ) {
        Demand demand = demandService.confirm(id, request);

        if (demand.getStatus() == AppConstants.DemandStatusEnum.APPROVED ||
                demand.getStatus() == AppConstants.DemandStatusEnum.REJECTED) {
            emailService.sendDemandConfirmEmail(demand);
        }
        return DemandResponse.convert(demand);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Demand Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete Demand",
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
        demandService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
