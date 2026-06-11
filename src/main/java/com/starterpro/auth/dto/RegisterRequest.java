package com.starterpro.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "New user registration payload")
public record RegisterRequest(
        @Schema(description = "User email address", example = "user@example.com")
        @NotBlank @Email String email,

        @Schema(description = "Password (min 8 characters)", example = "S3cur3P@ss!")
        @NotBlank @Size(min = 8, max = 128) String password
) {}
