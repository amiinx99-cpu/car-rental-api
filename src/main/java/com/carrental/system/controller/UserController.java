package com.carrental.system.controller;

import com.carrental.system.dto.ApiResponse;
import com.carrental.system.dto.UserDTO;
import com.carrental.system.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllUsers() {
        return respond(userService.getAllUsers(0), true);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<?>> getUser(@PathVariable int userId) {
        return respond(userService.getAllUsers(userId), true);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addUser(@RequestBody UserDTO user) {
        return respond(userService.addUser(user), false);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<?>> updateUser(@PathVariable int userId, @RequestBody UserDTO user) {
        user.setUserId(userId);
        return respond(userService.updateUser(user), false);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable int userId) {
        return respond(userService.deleteUser(userId), false);
    }

    private ResponseEntity<ApiResponse<?>> respond(ApiResponse<?> result, boolean notFoundOnFail) {
        if (result.isStatus()) {
            return ResponseEntity.ok(result);
        }
        return notFoundOnFail ? ResponseEntity.status(404).body(result) : ResponseEntity.badRequest().body(result);
    }
}
