package com.starterpro.auth.service;

import com.starterpro.auth.dto.LoginRequest;
import com.starterpro.auth.dto.RefreshRequest;
import com.starterpro.auth.dto.RegisterRequest;
import com.starterpro.auth.dto.TokenResponse;

/**
 * Contract for authentication operations: register, login, token refresh, and logout.
 */
public interface AuthService {

    TokenResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refresh(RefreshRequest request);

    void logout(RefreshRequest request);
}
