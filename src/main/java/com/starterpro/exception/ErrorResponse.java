package com.starterpro.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

/**
 * Standard error response envelope returned by {@link GlobalExceptionHandler} for all API errors.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard error response")
public record ErrorResponse(
        @Schema(description = "UTC timestamp of the error") Instant timestamp,
        @Schema(description = "HTTP status code") int status,
        @Schema(description = "Short error label") String error,
        @Schema(description = "Human-readable error message") String message,
        @Schema(description = "Request path that triggered the error") String path,
        @Schema(description = "Field-level validation errors, if applicable") Map<String, String> fieldErrors
) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path, null);
    }

    public static ErrorResponse withFieldErrors(int status, String error, String message, String path,
                                                 Map<String, String> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, error, message, path, fieldErrors);
    }
}
