package com.cosmosboard.gohealth.dto.response.city;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.entity.City;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CityResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(example = "ADANA", description = "City name", name = "name", type = "String")
    private String name;

    @Schema(example = "01", description = "City code", name = "code", type = "String")
    private String code;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city creation", nullable = true,
        name = "createdAt", type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city update", nullable = true,
        name = "updatedAt", type = "LocalDateTime")
    private LocalDateTime updatedAt;

    public static CityResponse convert(City city) {
        return CityResponse.builder()
            .id(city.getId())
            .name(city.getName())
            .code(city.getCode())
            .createdAt(city.getCreatedAt())
            .updatedAt(city.getUpdatedAt())
            .build();
    }

    public static CityResponse convert(City city, boolean isRelation) {
        CityResponse response = convert(city);

        if (isRelation) {
            response.setCreatedAt(null);
            response.setUpdatedAt(null);
        }

        return response;
    }
}
