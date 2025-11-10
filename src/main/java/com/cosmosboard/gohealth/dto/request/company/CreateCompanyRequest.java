package com.cosmosboard.gohealth.dto.request.company;

import com.cosmosboard.gohealth.dto.request.location.CreateLocationRequest;
import com.cosmosboard.gohealth.dto.annotation.UUID;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class CreateCompanyRequest {

    @NotBlank(message = "{not_blank}")
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "City id", name = "cityId", type = "String")
    private String cityId;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "District id", name = "districtId", type = "String")
    private String districtId;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "Vetfor A.Ş.", description = "name", name = "name", type = "String")
    private String name;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "Bir veteriner hizmetleri şirketidir.", description = "description", name = "description", type = "String")
    private String description;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "2. Cadde 10. Sokak No:25", description = "address", name = "address", type = "String")
    private String address;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "Yeğenler Vergi Dairesi", description = "tax_office", name = "tax_office", type = "String")
    private String tax_office;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "350258569", description = "tax_number", name = "tax_number", type = "String")
    private String tax_number;

    @Valid
    @ArraySchema(schema = @Schema(description = "Request body to create location", name = "locations", type = "List"))
    private List<CreateLocationRequest> locations;

    @ArraySchema(schema = @Schema(example = "ddd2edb7-603f-4389-936d-d182beff94ca", description = "Category id", name = "categories", type = "List"))
    private List<@UUID String> categories;
}