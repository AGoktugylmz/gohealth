package com.cosmosboard.gohealth.dto.response.location;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictResponse;
import com.cosmosboard.gohealth.entity.Location;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class LocationResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(name = "company", description = "Company of Location", type = "CompanyResponse")
    private CompanyResponse company;

    @Schema(example = "Lorem", description = "Name of Company", name = "name", type = "String")
    private String name;

    @Schema(example = "Lorem", description = "Description of Company", name = "description", type = "String")
    private String description;

    @Schema(name = "city", description = "City of Demand", nullable = true, type = "CityResponse")
    private CityResponse city;

    @Schema(name = "district", description = "District of Demand", nullable = true, type = "DistrictResponse")
    private DistrictResponse district;

    @Schema(name = "isActive", description = "Is active or not", type = "Boolean")
    private boolean isActive;

    @Schema(name = "categories", description = "Categories of Location", nullable = true, type = "List")
    private List<CategoryResponse> categories;

    public static LocationResponse convert(Location location) {
        return LocationResponse.builder()
                .id(location.getId())
                .company(null)
                .name(location.getName())
                .description(location.getDescription())
                .city(CityResponse.convert(location.getCity(), true))
                .district(DistrictResponse.convert(location.getDistrict(), true))
                .isActive(location.getIsActive())
                .categories(location.getCategories().stream().map(CategoryResponse::convert).toList())
                .build();
    }

    public static LocationResponse convert(Location location, boolean isRelation) {
        LocationResponse locationResponse = convert(location);
        if (isRelation) {
            locationResponse.setCompany(CompanyResponse.convert(location.getCompany()));
        }
        return locationResponse;
    }
}
