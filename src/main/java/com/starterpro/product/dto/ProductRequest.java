package com.starterpro.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "Payload for creating or updating a product")
public record ProductRequest(
        @Schema(description = "Product name", example = "Widget Pro")
        @NotBlank @Size(max = 255) String name,

        @Schema(description = "Optional product description", example = "High-quality widget")
        @Size(max = 2000) String description,

        @Schema(description = "Price in base currency", example = "29.99")
        @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal price
) {}
