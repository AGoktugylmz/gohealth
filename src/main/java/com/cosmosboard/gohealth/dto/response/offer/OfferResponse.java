package com.cosmosboard.gohealth.dto.response.offer;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.demand.DemandResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.Offer;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class OfferResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(name = "demand", description = "demand of Offer", nullable = true, type = "DemandResponse")
    private DemandResponse demand;

    @Schema(name = "company", description = "company of Offer", nullable = true, type = "CompanyResponse")
    private CompanyResponse company;

    @Schema(name = "category", description = "category of Offer", nullable = true, type = "CategoryResponse")
    private CategoryResponse category;

    @Schema(name = "price", description = "price of Offer", nullable = true, type = "Double")
    private BigDecimal price;

    @Schema(example = "2022-09-29T22:37:31", description = "transactionAt of Offer", name = "transactionAt",
            type = "LocalDateTime")
    private LocalDateTime transactionAt;

    @Schema(example = "2022-09-29T22:37:31", description = "cancelAt of Offer", name = "cancelAt",
            type = "LocalDateTime")
    private LocalDateTime cancelAt;

    @Schema(example = "WAITING", description = "Status of Offer", name = "status", type = "String")
    private String status;

    @Schema(name = "updatedBy", description = "updatedBy of Offer", nullable = true, type = "UpdatedUserResponse")
    private UserResponse updatedBy;

    @Schema(name = "employee", description = "employee of the Offer", nullable = true, type = "UpdatedUserResponse")
    private UserResponse employee;

    @ArraySchema(schema = @Schema(example = "started", description = "updates from employee", required = false, name = "updates", type = "String"))
    private List<String> updates;

    public static OfferResponse convert(Offer offer) {
        return convert(offer, true);
    }

    public static OfferResponse convert(Offer offer, boolean isRelation) {
        if (offer == null)
            return null;
        return OfferResponse.builder()
                .id(offer.getId())
                .demand(isRelation ? DemandResponse.convert(offer.getDemand(), isRelation): null)
                .company(CompanyResponse.convert(offer.getCompany(), isRelation))
                .price(offer.getPrice())
                .transactionAt(offer.getTransactionAt())
                .cancelAt(offer.getCancelAt())
                .status(offer.getStatus().name())
                .updatedBy(isRelation && offer.getUpdatedBy() != null ? UserResponse.convertUpdated(offer.getUpdatedBy()) : null)
                .employee(UserResponse.convertUpdated(offer.getEmployee() != null ? offer.getEmployee().getUser(): null))
                .updates(offer.getUpdates())
                .build();
    }
}
