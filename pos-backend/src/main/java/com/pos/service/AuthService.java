package com.pos.service;

import com.pos.model.dto.request.LoginRequest;
import com.pos.model.dto.response.AuthResponse;

public interface AuthService{
    AuthResponse login(LoginRequest request);
}