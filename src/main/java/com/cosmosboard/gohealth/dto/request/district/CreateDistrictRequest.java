package com.cosmosboard.gohealth.dto.request.district;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
public class CreateDistrictRequest {
    @NotBlank(message = "{not_blank}")
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "City id", name = "cityId", type = "String",
        required = true)
    private String cityId;

    @NotBlank(message = "{not_blank}")
    @Size(max = 50, message = "{max_length}")
    @Schema(example = "ALADAĞ", description = "District name", name = "name", type = "String", required = true)
    private String name;
}
