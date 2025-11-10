package com.cosmosboard.gohealth.dto.request.address;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
public class CreateAddressRequest {
    @NotBlank(message = "{not_blank}")
    @Size(min = 3, max = 50, message = "{min_max_length}")
    @Schema(example = "Home", description = "Name of the address", name = "name", type = "String")
    private String name;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "City id", name = "cityId", type = "String")
    private String cityId;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "ba0c8931-0a3a-4d7e-9302-52cd9559a320", description = "District id", name = "districtId",
        type = "String")
    private String districtId;

    @NotBlank(message = "{not_blank}")
    @Size(min = 10, max = 300, message = "{min_max_length}")
    @Schema(example = "Address", description = "123 Main St.", name = "address", type = "String")
    private String address;
}
