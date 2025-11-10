package com.cosmosboard.gohealth.dto.response.demand;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.address.AddressResponse;
import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.Demand;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class DemandResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(name = "user", description = "User of Demand", nullable = true, type = "UserResponse")
    private UserResponse user;

    @Schema(name = "category", description = "Category of Demand", nullable = true, type = "CategoryResponse")
    private CategoryResponse category;

    @Schema(name = "address", description = "Address of Demand", nullable = true, type = "AddressResponse")
    private AddressResponse address;

    @Schema(example = "Lorem", description = "Title of Demand", name = "title", type = "String")
    private String title;

    @Schema(example = "Lorem ipsum", description = "Content of Demand", name = "content", type = "String")
    private String content;

    @Schema(example = "2022-09-29T22:37:31", description = "Begin Date of Demand", name = "beginDate",
        type = "LocalDateTime")
    private LocalDateTime beginDate;

    @Schema(example = "2022-09-29T22:37:31", description = "End Date of Demand", name = "endDate",
        type = "LocalDateTime")
    private LocalDateTime endDate;

    @Schema(example = "WAITING", description = "Status of Demand", name = "status", type = "String")
    private String status;

    @Schema(example = "Lorem ipsum", description = "Status message of Demand", name = "statusMessage", type = "String")
    private String statusMessage;

    @Schema(example = "2022-09-29 22:37:31", description = "Date time field of Demand creation", name = "createdAt",
        type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29 22:37:31", description = "Date time field of Demand update", name = "updatedAt",
        type = "LocalDateTime")
    private LocalDateTime updatedAt;

    @Schema(name = "offers", description = "Offers associated with Demand", nullable = true, type = "List<OfferResponse>")
    private List<OfferResponse> offers;

    public static DemandResponse convert(Demand demand) {
        return DemandResponse.builder()
            .id(demand.getId())
            .user(UserResponse.convert(demand.getUser()))
            .category(CategoryResponse.convert(demand.getCategory(), true))
            .address(AddressResponse.convert(demand.getAddress(), true))
            .title(demand.getTitle())
            .content(demand.getContent())
            .beginDate(demand.getBeginDate())
            .endDate(demand.getEndDate())
            .status(demand.getStatus().name())
            .statusMessage(demand.getStatusMessage())
            .createdAt(demand.getCreatedAt())
            .updatedAt(demand.getUpdatedAt())
            .offers(null)
            .build();
    }

    public static DemandResponse convert(Demand demand, boolean isRelation) {
        DemandResponse response = convert(demand);

        if (isRelation) {
            response.setUser(null);
        }

        return response;
    }
}
