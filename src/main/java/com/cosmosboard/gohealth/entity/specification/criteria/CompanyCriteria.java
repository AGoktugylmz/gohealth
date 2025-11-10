package com.cosmosboard.gohealth.entity.specification.criteria;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public final class CompanyCriteria {
    private String name;

    private String description;

    private String cityID;

    private String districtID;

    private String address;

    private String tax_office;

    private String tax_number;

    private List<String> locations;

    private List<String> employees;

    private String q;
}