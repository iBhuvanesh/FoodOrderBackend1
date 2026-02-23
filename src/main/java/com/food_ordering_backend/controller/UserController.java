package com.food_ordering_backend.controller;

import com.food_ordering_backend.dto.response.ApiResponse;
import com.food_ordering_backend.dto.response.UserResponse;
import com.food_ordering_backend.entity.User;
import com.food_ordering_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Get current user profile
     * GET /api/v1/users/me
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getCurrentUserProfile() {
        UserResponse userResponse = userService.getCurrentUserProfile();
        ApiResponse response = new ApiResponse(true, "User profile retrieved successfully", userResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID
     * GET /api/v1/users/{userId}
     */
    @GetMapping("/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long userId) {
        UserResponse userResponse = userService.getUserById(userId);
        ApiResponse response = new ApiResponse(true, "User retrieved successfully", userResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Update current user profile
     * PUT /api/v1/users/me
     */
    @PutMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> updateUserProfile(@PathVariable Long id,@RequestBody User updatedUser) {
        UserResponse userResponse = userService.updateUserProfile(id,updatedUser);
        ApiResponse response = new ApiResponse(true, "User profile updated successfully", userResponse);
        return ResponseEntity.ok(response);
    }
}