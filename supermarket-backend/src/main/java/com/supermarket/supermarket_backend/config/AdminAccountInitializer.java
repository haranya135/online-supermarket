package com.supermarket.supermarket_backend.config;

import com.supermarket.supermarket_backend.entity.Role;
import com.supermarket.supermarket_backend.entity.User;
import com.supermarket.supermarket_backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Value("${app.admin.name}")
    private String adminName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (adminPassword == null ||
                    adminPassword.isBlank()) {

                throw new IllegalStateException(
                        "ADMIN_PASSWORD must be configured"
                );
            }

            String email = adminEmail.trim().toLowerCase();

            if (userRepository.existsByEmail(email)) {
                return;
            }

            User admin = new User();

            admin.setName(adminName);
            admin.setEmail(email);
            admin.setPassword(
                    passwordEncoder.encode(adminPassword)
            );
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            userRepository.save(admin);

            System.out.println(
                    "Initial ADMIN account created: " + email
            );
        };
    }
}