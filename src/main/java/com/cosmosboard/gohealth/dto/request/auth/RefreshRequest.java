package com.cosmosboard.gohealth.dto.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class RefreshRequest {
    @NotBlank(message = "{not_blank}")
    @Schema(example = "eyJhbGciOiJIUzUxMiJ...", description = "Token", required = true, name = "token", type = "String")
    private String token;
}
