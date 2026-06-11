package com.starterpro.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "JWT token pair returned after successful authentication")
public record TokenResponse(
        @Schema(description = "Short-lived access token (15 min)") String accessToken,
        @Schema(description = "Long-lived refresh token (7 days)") String refreshToken,
        @Schema(description = "Token type", example = "Bearer") String tokenType
) {
    public static TokenResponse of(String accessToken, String refreshToken) {
        return new TokenResponse(accessToken, refreshToken, "Bearer");
    }
}
