package com.cosmosboard.gohealth.dto.request.location;

import com.cosmosboard.gohealth.dto.annotation.UUID;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class UpdateLocationRequest {

    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "City id", name = "cityId", type = "String")
    private String cityId;

    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "District id", name = "districtId", type = "String")
    private String districtId;

    @Schema(example = "Vetfor A.Ş.", description = "name", name = "name", type = "String")
    private String name;

    @Schema(example = "Bir veteriner hizmetleri şirketidir.", description = "description", name = "description", type = "String")
    private String description;

    @Schema(example = "true", description = "Is active or not?", name = "isActive", type = "Boolean")
    private Boolean isActive = true;

    @ArraySchema(schema = @Schema(example = "ddd2edb7-603f-4389-936d-d182beff94ca", description = "Category id", name = "categories", type = "List"))
    private List<@UUID String> categories;
}