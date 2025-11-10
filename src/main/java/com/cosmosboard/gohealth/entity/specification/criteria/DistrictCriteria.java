package com.cosmosboard.gohealth.entity.specification.criteria;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class DistrictCriteria {
    private String cityId;

    private String q;
}
