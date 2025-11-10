package com.cosmosboard.gohealth.entity.specification.criteria;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
public final class OfferCriteria implements Serializable {
    private String userId;

    private String demandId;

    private String companyId;

    private String employee;

    private List<String> categoryIds;

    private Double price;

    private List<AppConstants.OfferStatusEnum> statuses;

    private String q;
}