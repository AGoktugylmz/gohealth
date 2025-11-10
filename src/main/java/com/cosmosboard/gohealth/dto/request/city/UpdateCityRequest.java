package com.cosmosboard.gohealth.dto.request.city;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Size;

@Getter
@Setter
public class UpdateCityRequest {
    @Size(min = 1, max = 50, message = "{min_max_length}")
    @Schema(example = "ADANA", description = "City name", name = "name", type = "String")
    private String name;

    @Size(min = 1, max = 3, message = "{min_max_length}")
    @Schema(example = "01", description = "City code", name = "code", type = "String")
    private String code;
}
