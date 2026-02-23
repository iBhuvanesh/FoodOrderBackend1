package com.food_ordering_backend.controller;

import com.food_ordering_backend.dto.request.RestaurantRequest;
import com.food_ordering_backend.dto.response.ApiResponse;
import com.food_ordering_backend.dto.response.RestaurantResponse;
import com.food_ordering_backend.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/restaurants")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    /**
     * Create a new restaurant (RESTAURANT_ADMIN only)
     * POST /api/v1/restaurants
     */
    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse restaurantResponse = restaurantService.createRestaurant(request);
        ApiResponse response = new ApiResponse(true, "Restaurant created successfully", restaurantResponse);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get all active restaurants (Public)
     * GET /api/v1/restaurants
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllActiveRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        ApiResponse response = new ApiResponse(true, "Restaurants retrieved successfully", restaurants);
        return ResponseEntity.ok(response);
    }

    /**
     * Get restaurant by ID (Public)
     * GET /api/v1/restaurants/{restaurantId}
     */
    @GetMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse> getRestaurantById(@PathVariable Long restaurantId) {
        RestaurantResponse restaurantResponse = restaurantService.getRestaurantById(restaurantId);
        ApiResponse response = new ApiResponse(true, "Restaurant retrieved successfully", restaurantResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Get my restaurants (RESTAURANT_ADMIN only)
     * GET /api/v1/restaurants/my-restaurants
     */
    @GetMapping("/my-restaurants")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getMyRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getMyRestaurants();
        ApiResponse response = new ApiResponse(true, "Your restaurants retrieved successfully", restaurants);
        return ResponseEntity.ok(response);
    }

    /**
     * Search restaurants (Public)
     * GET /api/v1/restaurants/search?keyword=pizza
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchRestaurants(@RequestParam String keyword) {
        List<RestaurantResponse> restaurants = restaurantService.searchRestaurants(keyword);
        ApiResponse response = new ApiResponse(true, "Search results retrieved successfully", restaurants);
        return ResponseEntity.ok(response);
    }

    /**
     * Get top rated restaurants (Public)
     * GET /api/v1/restaurants/top-rated
     */
    @GetMapping("/top-rated")
    public ResponseEntity<ApiResponse> getTopRatedRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getTopRatedRestaurants();
        ApiResponse response = new ApiResponse(true, "Top rated restaurants retrieved successfully", restaurants);
        return ResponseEntity.ok(response);
    }

    /**
     * Update restaurant (RESTAURANT_ADMIN only)
     * PUT /api/v1/restaurants/{restaurantId}
     */
    @PutMapping("/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> updateRestaurant(
            @PathVariable Long restaurantId,
            @Valid @RequestBody RestaurantRequest request) {
        RestaurantResponse restaurantResponse = restaurantService.updateRestaurant(restaurantId, request);
        ApiResponse response = new ApiResponse(true, "Restaurant updated successfully", restaurantResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete restaurant (Soft delete - RESTAURANT_ADMIN only)
     * DELETE /api/v1/restaurants/{restaurantId}
     */
    @DeleteMapping("/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> deleteRestaurant(@PathVariable Long restaurantId) {
        restaurantService.deleteRestaurant(restaurantId);
        ApiResponse response = new ApiResponse(true, "Restaurant deleted successfully");
        return ResponseEntity.ok(response);
    }
}