package com.starterpro.auth.controller;

import com.starterpro.auth.dto.LoginRequest;
import com.starterpro.auth.dto.RefreshRequest;
import com.starterpro.auth.dto.RegisterRequest;
import com.starterpro.auth.dto.TokenResponse;
import com.starterpro.auth.service.AuthService;
import com.starterpro.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, login, token refresh and logout")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user account",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Account created, tokens returned"),
                    @ApiResponse(responseCode = "400", description = "Validation error",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Email already in use",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive JWT tokens",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Authentication successful"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Exchange a valid refresh token for a new token pair",
            responses = {
                    @ApiResponse(responseCode = "200", description = "New token pair issued"),
                    @ApiResponse(responseCode = "400", description = "Invalid or expired refresh token",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Revoke the given refresh token",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Token revoked (idempotent)")
            })
    public void logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
    }
}
