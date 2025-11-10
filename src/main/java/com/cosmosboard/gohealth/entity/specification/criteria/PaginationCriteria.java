package com.cosmosboard.gohealth.entity.specification.criteria;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaginationCriteria {
    private Integer page;

    private Integer size;

    private String sortBy;

    private String sort;

    private String[] columns;
}