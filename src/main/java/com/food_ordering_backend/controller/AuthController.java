package com.food_ordering_backend.controller;

import com.food_ordering_backend.dto.request.LoginRequest;
import com.food_ordering_backend.dto.request.RegisterRequest;
import com.food_ordering_backend.dto.response.ApiResponse;
import com.food_ordering_backend.dto.response.JwtResponse;
import com.food_ordering_backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Register a new user
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        JwtResponse jwtResponse = authService.register(registerRequest);
        ApiResponse response = new ApiResponse(true, "User registered successfully", jwtResponse);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Login user
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.login(loginRequest);
        ApiResponse response = new ApiResponse(true, "Login successful", jwtResponse);
        return ResponseEntity.ok(response);
    }

}