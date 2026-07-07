package com.carrental.system.service;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.UserDTO;
import com.carrental.system.model.User;
import com.carrental.system.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ApiResponse<?> getAllUsers(Integer userId) {
        try {
            if (userId != null && userId != 0) {
                return userRepository.findById(userId)
                        .map(u -> ApiResponse.success("Users found", (Object) toDto(u)))
                        .orElseGet(() -> ApiResponse.failure("User not found"));
            }
            List<UserDTO> data = userRepository.findAllByOrderByUserIdDesc()
                    .stream().map(this::toDto).collect(Collectors.toList());
            if (data.isEmpty()) {
                return ApiResponse.failure("User not found");
            }
            return ApiResponse.success("Users found", data);
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> addUser(UserDTO dto) {
        try {
            User u = new User();
            u.setFullName(dto.getFullName());
            u.setEmail(dto.getEmail());
            u.setPasswordHash(dto.getPasswordHash());
            u.setRole(dto.getRole());
            u.setIsActive(true);
            userRepository.save(u);
            return ApiResponse.success("User added successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> updateUser(UserDTO dto) {
        try {
            return userRepository.findById(dto.getUserId()).map(u -> {
                u.setFullName(dto.getFullName());
                u.setEmail(dto.getEmail());
                u.setRole(dto.getRole());
                u.setIsActive(dto.getIsActive());
                userRepository.save(u);
                return ApiResponse.success("User updated successfully");
            }).orElseGet(() -> ApiResponse.failure("User update failed"));
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    public ApiResponse<?> deleteUser(int userId) {
        try {
            if (!userRepository.existsById(userId)) {
                return ApiResponse.failure("User deletion failed");
            }
            userRepository.deleteById(userId);
            return ApiResponse.success("User deleted successfully");
        } catch (Exception ex) {
            return ApiResponse.failure(ex.getMessage());
        }
    }

    private UserDTO toDto(User u) {
        return new UserDTO(
                u.getUserId(), u.getFullName(), u.getEmail(), u.getPasswordHash(),
                u.getRole(), u.getIsActive(), u.getCreatedAt()
        );
    }
}
