package com.cosmosboard.gohealth.dto.request.offer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class CancelOfferRequest {

    @NotBlank(message = "{not_blank}")
    @Schema(example = "message", description = "Cancel status message", name = "message", type = "String")
    private String message;
}
