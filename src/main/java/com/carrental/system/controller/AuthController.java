package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.LoginRequestDTO;
import com.carrental.system.dto.RegisterRequestDTO;
import com.carrental.system.dto.UserDTO;
import com.carrental.system.service.AuthService;
import com.carrental.system.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginRequestDTO request) {
        ApiResponse<?> result = authService.login(request);
        return result.isStatus() ? ResponseEntity.ok(result) : ResponseEntity.status(401).body(result);
    }

    // Public self-registration always creates a "User" role account.
    // Admin accounts must be created via POST /api/users by an existing admin.
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@RequestBody RegisterRequestDTO request) {
        UserDTO dto = new UserDTO();
        dto.setFullName(request.getFullName());
        dto.setEmail(request.getEmail());
        dto.setPasswordHash(request.getPassword());
        dto.setRole("User");
        ApiResponse<?> result = userService.addUser(dto);
        return result.isStatus() ? ResponseEntity.ok(result) : ResponseEntity.badRequest().body(result);
    }
}
