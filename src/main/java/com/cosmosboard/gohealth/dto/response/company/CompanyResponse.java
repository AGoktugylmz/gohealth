package com.cosmosboard.gohealth.dto.response.company;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictResponse;
import com.cosmosboard.gohealth.dto.response.employee.EmployeeResponse;
import com.cosmosboard.gohealth.dto.response.location.LocationResponse;
import com.cosmosboard.gohealth.entity.Company;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Builder
public class CompanyResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(example = "Lorem", description = "Name of Company", name = "name", type = "String")
    private String name;

    @Schema(example = "Lorem", description = "Description of Company", name = "description", type = "String")
    private String description;

    @Schema(name = "city", description = "City of Demand", nullable = true, type = "CityResponse")
    private CityResponse city;

    @Schema(name = "district", description = "District of Demand", nullable = true, type = "DistrictResponse")
    private DistrictResponse district;

    @Schema(name = "address", description = "Address of Demand", type = "String")
    private String address;

    @Schema(example = "Lorem", description = "Tax Number of Company", name = "tax_number", type = "String")
    private String tax_number;

    @Schema(example = "Lorem", description = "Tax Office of Company", name = "tax_office", type = "String")
    private String tax_office;

    @ArraySchema(schema = @Schema(description = "Locations of Company", name = "locations", type = "Set"))
    private List<LocationResponse> locations;

    @Schema(name = "employees", description = "Employees of Company", type = "List")
    private List<EmployeeResponse> employees;

    @Schema(name = "categories", description = "Categories of Company", type = "List")
    private List<CategoryResponse> categories;

    @Schema(example = "WAITING", description = "Status of Company", name = "status", type = "String")
    private String status;

    public static CompanyResponse convert(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .description(company.getDescription())
                .city(CityResponse.convert(company.getCity(), true))
                .district(DistrictResponse.convert(company.getDistrict(), true))
                .address(company.getAddress())
                .status(company.getStatus().name())
            .build();
    }

    public static CompanyResponse convert(Company company, boolean isRelation) {
        CompanyResponse response = convert(company);

        if (isRelation) {
            List<LocationResponse> locationResponses = company.getLocations().stream()
                    .map(LocationResponse::convert)
                    .toList();
            response.setLocations(locationResponses);

            List<EmployeeResponse> employeeResponses = company.getEmployees().stream()
                    .map(e -> EmployeeResponse.convert(e, false))
                    .toList();
            response.setEmployees(employeeResponses);

            List<CategoryResponse> categoriesResponses = company.getCategories().stream()
                    .map(e -> CategoryResponse.convert(e, false))
                    .toList();
            response.setCategories(categoriesResponses);
        }

        return response;
    }
}
