package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.AuthResponseDTO;
import com.supermarket.supermarket_backend.dto.LoginRequestDTO;
import com.supermarket.supermarket_backend.dto.RegisterRequestDTO;

import com.supermarket.supermarket_backend.entity.Role;
import com.supermarket.supermarket_backend.entity.User;

import com.supermarket.supermarket_backend.repository.UserRepository;

import com.supermarket.supermarket_backend.security.JwtService;
import com.supermarket.supermarket_backend.service.AuthService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration}")
    private long expiration;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // CUSTOMER REGISTRATION
    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        // Public registration always creates CUSTOMER
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);

        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPassword())
                        .authorities("ROLE_CUSTOMER")
                        .build();

        String token = jwtService.generateToken(userDetails);

        return buildResponse(user, token);
    }

    // USER LOGIN
    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {

        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.password()
                )
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPassword())
                        .authorities(
                                "ROLE_" + user.getRole().name()
                        )
                        .build();

        String token = jwtService.generateToken(userDetails);

        return buildResponse(user, token);
    }

    private AuthResponseDTO buildResponse(
            User user,
            String token) {

        return new AuthResponseDTO(
                token,
                "Bearer",
                expiration / 1000,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}