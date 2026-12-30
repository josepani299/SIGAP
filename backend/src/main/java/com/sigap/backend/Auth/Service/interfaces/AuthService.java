package com.sigap.backend.Auth.Service.interfaces;

import com.sigap.backend.Auth.Dto.RegisterRequest;
import com.sigap.backend.Auth.Dto.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
}