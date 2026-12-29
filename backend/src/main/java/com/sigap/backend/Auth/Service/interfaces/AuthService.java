package com.sigap.backend.Auth.Service.interfaces;

import com.sigap.backend.Auth.dto.request.RegisterRequest;
import com.sigap.backend.Auth.dto.response.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
}