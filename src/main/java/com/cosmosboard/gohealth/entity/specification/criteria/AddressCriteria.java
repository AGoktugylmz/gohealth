package com.cosmosboard.gohealth.entity.specification.criteria;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class AddressCriteria {
    private String userId;

    private String cityId;

    private String districtId;

    private String q;
}