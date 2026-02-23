package com.food_ordering_backend.dto.response;

import com.food_ordering_backend.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long restaurantId;
    private String restaurantName;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String deliveryAddress;
    private String specialInstructions;
    private LocalDateTime orderDate;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> items;
}