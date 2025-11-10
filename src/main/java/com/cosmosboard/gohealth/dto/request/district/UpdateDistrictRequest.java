package com.cosmosboard.gohealth.dto.request.district;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Size;

@Getter
@Setter
public class UpdateDistrictRequest {
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "City id", name = "cityId", type = "String")
    private String cityId;

    @Size(min = 1, max = 50, message = "{min_max_length}")
    @Schema(example = "ALADAĞ", description = "District name", name = "name", type = "String")
    private String name;
}
