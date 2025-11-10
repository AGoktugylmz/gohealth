package com.cosmosboard.gohealth.dto.response.district;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.entity.District;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class DistrictResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(name = "city", description = "City of District", nullable = true, type = "CityResponse")
    private CityResponse city;

    @Schema(example = "ALADAĞ", description = "District name", name = "name", type = "String")
    private String name;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city creation", name = "createdAt",
        type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city update", name = "updatedAt",
        type = "LocalDateTime")
    private LocalDateTime updatedAt;

    public static DistrictResponse convert(District district) {
        return DistrictResponse.builder()
            .id(district.getId())
            .city(CityResponse.convert(district.getCity(), true))
            .name(district.getName())
            .createdAt(district.getCreatedAt())
            .updatedAt(district.getUpdatedAt())
            .build();
    }

    public static DistrictResponse convert(District district, Boolean isExcludeCity) {
        DistrictResponse response = convert(district);

        if (isExcludeCity) {
            response.setCity(null);
        }

        return response;
    }

    public static DistrictResponse convert(District district, Boolean isExcludeCity, Boolean isRelation) {
        DistrictResponse response = convert(district);

        if (isExcludeCity) {
            response.setCity(null);
        }

        if (isRelation) {
            response.setCreatedAt(null);
            response.setUpdatedAt(null);
        }

        return response;
    }
}
