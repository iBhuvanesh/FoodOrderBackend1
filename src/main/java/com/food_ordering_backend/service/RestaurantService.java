package com.food_ordering_backend.service;

import com.food_ordering_backend.dto.request.RestaurantRequest;
import com.food_ordering_backend.dto.response.RestaurantResponse;
import com.food_ordering_backend.entity.Restaurant;
import com.food_ordering_backend.entity.Role;
import com.food_ordering_backend.entity.User;
import com.food_ordering_backend.exception.ResourceNotFoundException;
import com.food_ordering_backend.exception.UnauthorizedException;
import com.food_ordering_backend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserService userService;

    // Get all active restaurants
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    // Get restaurant by ID
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));
        return mapToRestaurantResponse(restaurant);
    }

    // Search restaurants
    @Transactional(readOnly = true)
    public List<RestaurantResponse> searchRestaurants(String keyword) {
        return restaurantRepository.searchRestaurants(keyword)
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    // Get top rated restaurants
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getTopRatedRestaurants() {
        return restaurantRepository.findTopRatedRestaurants()
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    // Get restaurants owned by current user
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getMyRestaurants() {
        User currentUser = userService.getCurrentUser();

        if (!currentUser.getRole().equals(Role.RESTAURANT_ADMIN)) {
            throw new UnauthorizedException("Only restaurant admins can access this resource");
        }

        return restaurantRepository.findByOwnerId(currentUser.getId())
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    // Create restaurant
    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        User currentUser = userService.getCurrentUser();

        if (!currentUser.getRole().equals(Role.RESTAURANT_ADMIN)) {
            throw new UnauthorizedException("Only restaurant admins can create restaurants");
        }

        Restaurant restaurant = Restaurant.builder()
                .owner(currentUser)
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .imageUrl(request.getImageUrl())
                .isActive(true)
                .build();

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(savedRestaurant);
    }

    // Update restaurant
    @Transactional
    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));

        User currentUser = userService.getCurrentUser();

        // Check if current user is the owner
        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to update this restaurant");
        }

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setImageUrl(request.getImageUrl());

        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(updatedRestaurant);
    }

    // Delete restaurant (soft delete)
    @Transactional
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", id));

        User currentUser = userService.getCurrentUser();

        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to delete this restaurant");
        }

        restaurant.setIsActive(false);
        restaurantRepository.save(restaurant);
    }

    // Map Restaurant to RestaurantResponse
    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .ownerId(restaurant.getOwner().getId())
                .ownerName(restaurant.getOwner().getFullName())
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .address(restaurant.getAddress())
                .phoneNumber(restaurant.getPhoneNumber())
                .openingTime(restaurant.getOpeningTime())
                .closingTime(restaurant.getClosingTime())
                .isActive(restaurant.getIsActive())
                .rating(restaurant.getRating())
                .imageUrl(restaurant.getImageUrl())
                .totalMenuItems(restaurant.getMenuItems().size())
                .createdAt(restaurant.getCreatedAt())
                .updatedAt(restaurant.getUpdatedAt())
                .build();
    }
}