package com.starterpro.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token payload")
public record RefreshRequest(
        @Schema(description = "The refresh token obtained at login") @NotBlank String refreshToken
) {}
