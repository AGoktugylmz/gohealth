package com.cosmosboard.gohealth.dto.response.address;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import com.cosmosboard.gohealth.entity.Address;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class AddressResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(name = "user", description = "User of Address", nullable = true, type = "UserResponse")
    private UserResponse user;

    @Schema(name = "city", description = "City of Address", nullable = true, type = "CityResponse")
    private CityResponse city;

    @Schema(name = "district", description = "District of Address", nullable = true, type = "DistrictResponse")
    private DistrictResponse district;

    @Schema(example = "Home", description = "Address name", name = "name", type = "String")
    private String name;

    @Schema(example = "123 Main St.", description = "Address", name = "address", type = "String")
    private String address;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of address creation", name = "createdAt",
        type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of address update", name = "updatedAt",
        type = "LocalDateTime")
    private LocalDateTime updatedAt;

    public static AddressResponse convert(Address address, Boolean isRelation) {
        AddressResponse response = AddressResponse.builder()
                .id(address.getId())
                .user(null)
                .city(CityResponse.convert(address.getCity(), true))
                .district(DistrictResponse.convert(address.getDistrict(), true, true))
                .name(address.getName())
                .address(address.getAddress())
                .createdAt(address.getCreatedAt())
                .updatedAt(address.getUpdatedAt())
                .build();

        if (isRelation) {
            response.setUser(UserResponse.convert(address.getUser()));
        }

        return response;
    }
}
