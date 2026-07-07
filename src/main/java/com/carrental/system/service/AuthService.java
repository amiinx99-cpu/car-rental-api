package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.LoginRequestDTO;
import com.carrental.system.dto.LoginResponseDTO;
import com.carrental.system.model.User;
import com.carrental.system.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // NOTE: passwords are compared in plain text here, matching the original
    // C# project's behavior (PasswordHash was never actually hashed there either).
    // For a production system, replace this with BCryptPasswordEncoder.matches(...).
    public ApiResponse<?> login(LoginRequestDTO request) {
        try {
            User user = userRepository.findByEmail(request.getEmail()).orElse(null);
            if (user == null || !user.getPasswordHash().equals(request.getPassword())) {
                return ApiResponse.failure("Invalid email or password");
            }
            if (!Boolean.TRUE.equals(user.getIsActive())) {
                return ApiResponse.failure("This account has been deactivated");
            }
            LoginResponseDTO response = new LoginResponseDTO(
                    user.getUserId(), user.getFullName(), user.getEmail(), user.getRole()
            );
            return ApiResponse.success("Login successful", response);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }
}
