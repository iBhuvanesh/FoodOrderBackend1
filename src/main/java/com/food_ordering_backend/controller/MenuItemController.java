package com.food_ordering_backend.controller;


import com.food_ordering_backend.dto.request.MenuItemRequest;
import com.food_ordering_backend.dto.response.ApiResponse;
import com.food_ordering_backend.dto.response.MenuItemResponse;
import com.food_ordering_backend.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/menu-items")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MenuItemController {

    @Autowired
    private MenuItemService menuItemService;

    /**
     * Create menu item (RESTAURANT_ADMIN only)
     * POST /api/v1/menu-items/restaurant/{restaurantId}
     */
    @PostMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> createMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse menuItemResponse = menuItemService.createMenuItem(restaurantId, request);
        ApiResponse response = new ApiResponse(true, "Menu item created successfully", menuItemResponse);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get available menu items by restaurant (Public)
     * GET /api/v1/menu-items/restaurant/{restaurantId}
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ApiResponse> getMenuItemsByRestaurant(@PathVariable Long restaurantId) {
        List<MenuItemResponse> menuItems = menuItemService.getMenuItemsByRestaurant(restaurantId);
        ApiResponse response = new ApiResponse(true, "Menu items retrieved successfully", menuItems);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all menu items by restaurant including unavailable (RESTAURANT_ADMIN only)
     * GET /api/v1/menu-items/restaurant/{restaurantId}/all
     */
    @GetMapping("/restaurant/{restaurantId}/all")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getAllMenuItemsByRestaurant(@PathVariable Long restaurantId) {
        List<MenuItemResponse> menuItems = menuItemService.getAllMenuItemsByRestaurant(restaurantId);
        ApiResponse response = new ApiResponse(true, "All menu items retrieved successfully", menuItems);
        return ResponseEntity.ok(response);
    }

    /**
     * Get menu item by ID (Public)
     * GET /api/v1/menu-items/{menuItemId}
     */
    @GetMapping("/{menuItemId}")
    public ResponseEntity<ApiResponse> getMenuItemById(@PathVariable Long menuItemId) {
        MenuItemResponse menuItemResponse = menuItemService.getMenuItemById(menuItemId);
        ApiResponse response = new ApiResponse(true, "Menu item retrieved successfully", menuItemResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Get menu items by category (Public)
     * GET /api/v1/menu-items/restaurant/{restaurantId}/category/{category}
     */
    @GetMapping("/restaurant/{restaurantId}/category/{category}")
    public ResponseEntity<ApiResponse> getMenuItemsByCategory(
            @PathVariable Long restaurantId,
            @PathVariable String category) {
        List<MenuItemResponse> menuItems = menuItemService.getMenuItemsByCategory(restaurantId, category);
        ApiResponse response = new ApiResponse(true, "Menu items by category retrieved successfully", menuItems);
        return ResponseEntity.ok(response);
    }

    /**
     * Get categories by restaurant (Public)
     * GET /api/v1/menu-items/restaurant/{restaurantId}/categories
     */
    @GetMapping("/restaurant/{restaurantId}/categories")
    public ResponseEntity<ApiResponse> getCategoriesByRestaurant(@PathVariable Long restaurantId) {
        List<String> categories = menuItemService.getCategoriesByRestaurant(restaurantId);
        ApiResponse response = new ApiResponse(true, "Categories retrieved successfully", categories);
        return ResponseEntity.ok(response);
    }

    /**
     * Get vegetarian items (Public)
     * GET /api/v1/menu-items/restaurant/{restaurantId}/vegetarian
     */
    @GetMapping("/restaurant/{restaurantId}/vegetarian")
    public ResponseEntity<ApiResponse> getVegetarianItems(@PathVariable Long restaurantId) {
        List<MenuItemResponse> menuItems = menuItemService.getVegetarianItems(restaurantId);
        ApiResponse response = new ApiResponse(true, "Vegetarian items retrieved successfully", menuItems);
        return ResponseEntity.ok(response);
    }

    /**
     * Update menu item (RESTAURANT_ADMIN only)
     * PUT /api/v1/menu-items/{menuItemId}
     */
    @PutMapping("/{restaurantId}/{menuItemId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> updateMenuItem(
            @PathVariable Long restaurantId,
            @PathVariable Long menuItemId,
            @Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse menuItemResponse = menuItemService.updateMenuItem(restaurantId,menuItemId, request);
        ApiResponse response = new ApiResponse(true, "Menu item updated successfully", menuItemResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete menu item (RESTAURANT_ADMIN only)
     * DELETE /api/v1/menu-items/{menuItemId}
     */
    @DeleteMapping("/{restaurantId}/{menuItemId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> deleteMenuItem(@PathVariable Long restaurantId,@PathVariable Long menuItemId) {
        menuItemService.deleteMenuItem(restaurantId,menuItemId);
        ApiResponse response = new ApiResponse(true, "Menu item deleted successfully");
        return ResponseEntity.ok(response);
    }
}