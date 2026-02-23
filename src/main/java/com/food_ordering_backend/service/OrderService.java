package com.food_ordering_backend.service;

import com.food_ordering_backend.dto.request.OrderItemRequest;
import com.food_ordering_backend.dto.request.OrderRequest;
import com.food_ordering_backend.dto.response.OrderItemResponse;
import com.food_ordering_backend.dto.response.OrderResponse;
import com.food_ordering_backend.entity.*;
import com.food_ordering_backend.exception.BadRequestException;
import com.food_ordering_backend.exception.ResourceNotFoundException;
import com.food_ordering_backend.exception.UnauthorizedException;
import com.food_ordering_backend.repository.MenuItemRepository;
import com.food_ordering_backend.repository.OrderRepository;
import com.food_ordering_backend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        User currentUser = userService.getCurrentUser();

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", request.getRestaurantId()));

        if (!restaurant.getIsActive()) {
            throw new BadRequestException("Restaurant is not active");
        }

        // Create order
        Order order = Order.builder()
                .user(currentUser)
                .restaurant(restaurant)
                .deliveryAddress(request.getDeliveryAddress())
                .specialInstructions(request.getSpecialInstructions())
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        // Add order items and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemRequest : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemRequest.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", itemRequest.getMenuItemId()));

            if (!menuItem.getIsAvailable()) {
                throw new BadRequestException("Menu item " + menuItem.getName() + " is not available");
            }

            if (!menuItem.getRestaurant().getId().equals(request.getRestaurantId())) {
                throw new BadRequestException("All items must be from the same restaurant");
            }

            BigDecimal itemTotal = menuItem.getPrice().multiply(new BigDecimal(itemRequest.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemRequest.getQuantity())
                    .price(menuItem.getPrice())
                    .build();

            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        return mapToOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        User currentUser = userService.getCurrentUser();
        return orderRepository.findByUserIdOrderByOrderDateDesc(currentUser.getId())
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        User currentUser = userService.getCurrentUser();

        // Check authorization
        boolean isOwner = order.getUser().getId().equals(currentUser.getId());
        boolean isRestaurantOwner = order.getRestaurant().getOwner().getId().equals(currentUser.getId());

        if (!isOwner && !isRestaurantOwner) {
            throw new UnauthorizedException("You don't have permission to view this order");
        }

        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrders(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        User currentUser = userService.getCurrentUser();
        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only view orders for your own restaurants");
        }

        return orderRepository.findByRestaurantIdOrderByOrderDateDesc(restaurantId)
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrdersByStatus(Long restaurantId, OrderStatus status) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        User currentUser = userService.getCurrentUser();
        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only view orders for your own restaurants");
        }

        return orderRepository.findByRestaurantIdAndStatus(restaurantId, status)
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        User currentUser = userService.getCurrentUser();

        // Only restaurant owner can update order status
        if (!order.getRestaurant().getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Only restaurant owner can update order status");
        }

        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        return mapToOrderResponse(updatedOrder);
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        User currentUser = userService.getCurrentUser();

        // Only order owner can cancel
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only cancel your own orders");
        }

        // Can only cancel if order is PENDING or CONFIRMED
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException("Order cannot be cancelled at this stage");
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
        return mapToOrderResponse(cancelledOrder);
    }

    // Helper method to validate status transitions
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Define valid transitions
        switch (currentStatus) {
            case PENDING:
                if (newStatus != OrderStatus.CONFIRMED && newStatus != OrderStatus.CANCELLED) {
                    throw new BadRequestException("Invalid status transition from PENDING");
                }
                break;
            case CONFIRMED:
                if (newStatus != OrderStatus.PREPARING && newStatus != OrderStatus.CANCELLED) {
                    throw new BadRequestException("Invalid status transition from CONFIRMED");
                }
                break;
            case PREPARING:
                if (newStatus != OrderStatus.OUT_FOR_DELIVERY && newStatus != OrderStatus.CANCELLED) {
                    throw new BadRequestException("Invalid status transition from PREPARING");
                }
                break;
            case OUT_FOR_DELIVERY:
                if (newStatus != OrderStatus.DELIVERED) {
                    throw new BadRequestException("Invalid status transition from OUT_FOR_DELIVERY");
                }
                break;
            case DELIVERED:
            case CANCELLED:
                throw new BadRequestException("Cannot change status of completed or cancelled orders");
        }
    }

    // Helper method to map Order to OrderResponse
    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(this::mapToOrderItemResponse)
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userName(order.getUser().getFullName())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .deliveryAddress(order.getDeliveryAddress())
                .specialInstructions(order.getSpecialInstructions())
                .orderDate(order.getOrderDate())
                .updatedAt(order.getUpdatedAt())
                .items(itemResponses)
                .build();
    }

    // Helper method to map OrderItem to OrderItemResponse
    private OrderItemResponse mapToOrderItemResponse(OrderItem orderItem) {
        BigDecimal subtotal = orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()));

        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .menuItemId(orderItem.getMenuItem().getId())
                .menuItemName(orderItem.getMenuItem().getName())
                .menuItemImage(orderItem.getMenuItem().getImageUrl())
                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .subtotal(subtotal)
                .build();
    }
}