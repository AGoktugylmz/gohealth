package com.cosmosboard.gohealth.dto.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class ResendActivationEmailRequest {
    @NotBlank(message = "{not_blank}")
    @Email(message = "{invalid_email}")
    @Schema(example = "lorem@ipsum.com", description = "Email of the user", required = true, name = "email",
        type = "String")
    private String email;
}
