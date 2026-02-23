package com.food_ordering_backend.controller;

import com.food_ordering_backend.dto.request.OrderRequest;
import com.food_ordering_backend.dto.response.ApiResponse;
import com.food_ordering_backend.dto.response.OrderResponse;
import com.food_ordering_backend.entity.OrderStatus;
import com.food_ordering_backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/orders")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * Create a new order (Authenticated users)
     * POST /api/v1/orders
     */
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse orderResponse = orderService.createOrder(request);
        ApiResponse response = new ApiResponse(true, "Order created successfully", orderResponse);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get my orders (Authenticated users)
     * GET /api/v1/orders/my-orders
     */
    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('USER') or hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getMyOrders() {
        List<OrderResponse> orders = orderService.getMyOrders();
        ApiResponse response = new ApiResponse(true, "Your orders retrieved successfully", orders);
        return ResponseEntity.ok(response);
    }

    /**
     * Get order by ID (Order owner or restaurant owner)
     * GET /api/v1/orders/{orderId}
     */
    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('USER') or hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getOrderById(@PathVariable Long orderId) {
        OrderResponse orderResponse = orderService.getOrderById(orderId);
        ApiResponse response = new ApiResponse(true, "Order retrieved successfully", orderResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all orders for a restaurant (RESTAURANT_ADMIN only)
     * GET /api/v1/orders/restaurant/{restaurantId}
     */
    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getRestaurantOrders(@PathVariable Long restaurantId) {
        List<OrderResponse> orders = orderService.getRestaurantOrders(restaurantId);
        ApiResponse response = new ApiResponse(true, "Restaurant orders retrieved successfully", orders);
        return ResponseEntity.ok(response);
    }

    /**
     * Get restaurant orders by status (RESTAURANT_ADMIN only)
     * GET /api/v1/orders/restaurant/{restaurantId}/status/{status}
     */
    @GetMapping("/restaurant/{restaurantId}/status/{status}")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> getRestaurantOrdersByStatus(
            @PathVariable Long restaurantId,
            @PathVariable OrderStatus status) {
        List<OrderResponse> orders = orderService.getRestaurantOrdersByStatus(restaurantId, status);
        ApiResponse response = new ApiResponse(true, "Orders by status retrieved successfully", orders);
        return ResponseEntity.ok(response);
    }

    /**
     * Update order status (RESTAURANT_ADMIN only)
     * PUT /api/v1/orders/{orderId}/status
     */
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        OrderResponse orderResponse = orderService.updateOrderStatus(orderId, status);
        ApiResponse response = new ApiResponse(true, "Order status updated successfully", orderResponse);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel order (Order owner only)
     * PUT /api/v1/orders/{orderId}/cancel
     */
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('USER') or hasRole('RESTAURANT_ADMIN')")
    public ResponseEntity<ApiResponse> cancelOrder(@PathVariable Long orderId) {
        OrderResponse orderResponse = orderService.cancelOrder(orderId);
        ApiResponse response = new ApiResponse(true, "Order cancelled successfully", orderResponse);
        return ResponseEntity.ok(response);
    }
}