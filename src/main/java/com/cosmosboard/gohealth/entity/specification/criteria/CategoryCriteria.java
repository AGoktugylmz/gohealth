package com.cosmosboard.gohealth.entity.specification.criteria;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class CategoryCriteria {
    private Boolean isActive;

    private String q;
}
