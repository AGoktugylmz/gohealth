package com.cosmosboard.gohealth.dto.response.auth;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.user.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TokenResponse extends BaseResponse {
    @Schema(example = "eyJhbGciOiJIUzUxMiJ9...", description = "Token", required = true, name = "token",
        type = "String")
    private String token;

    @Schema(example = "eyJhbGciOiJIUzUxMiJ9...", description = "Refresh Token", required = true, name = "refreshToken",
        type = "String")
    private String refreshToken;

    @Schema(example = "3600", description = "Expires In", required = true, name = "expiresIn", type = "Long")
    private Long expiresIn;

    private UserResponse user;
}
