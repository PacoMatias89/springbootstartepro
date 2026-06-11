package com.starterpro.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Login credentials")
public record LoginRequest(
        @Schema(description = "Registered email", example = "user@example.com")
        @NotBlank @Email String email,

        @Schema(description = "Account password", example = "S3cur3P@ss!")
        @NotBlank String password
) {}
