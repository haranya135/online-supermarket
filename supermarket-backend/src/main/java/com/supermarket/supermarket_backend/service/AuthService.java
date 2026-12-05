package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.RegisterRequestDTO;
import com.supermarket.supermarket_backend.dto.LoginRequestDTO;
import com.supermarket.supermarket_backend.dto.AuthResponseDTO;

public interface AuthService {

    AuthResponseDTO register(RegisterRequestDTO request);

    AuthResponseDTO login(LoginRequestDTO request);
}