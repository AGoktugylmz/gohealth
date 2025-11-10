package com.cosmosboard.gohealth.dto.request.offer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter
@Setter
public class ConfirmOfferRequest {
    @NotBlank(message = "{not_blank}")
    @Pattern(regexp = "ACCEPTED|REJECTED", message = "Invalid value. Should be either ACCEPTED or REJECTED.")
    @Schema(example = "APPROVED", description = "Status of the user", required = true, name = "status", type = "String",
            allowableValues = {"WAITING", "ACCEPTED", "REJECTED", "CANCELLED", "FINISHED"})
    private String status;

    @Size(max = 500, message = "{max_length}")
    @Schema(example = "Lorem ipsum", description = "Status message of the offer", name = "statusMessage", title = "String")
    private String statusMessage;
}
