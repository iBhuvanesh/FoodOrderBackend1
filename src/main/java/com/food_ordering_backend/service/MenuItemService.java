package com.food_ordering_backend.service;

import com.food_ordering_backend.dto.request.MenuItemRequest;
import com.food_ordering_backend.dto.response.MenuItemResponse;
import com.food_ordering_backend.entity.MenuItem;
import com.food_ordering_backend.entity.Restaurant;
import com.food_ordering_backend.entity.User;
import com.food_ordering_backend.exception.ResourceNotFoundException;
import com.food_ordering_backend.exception.UnauthorizedException;
import com.food_ordering_backend.repository.MenuItemRepository;
import com.food_ordering_backend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuItemService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private UserService userService;

    // Get all menu items for a restaurant
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuItemsByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId)
                .stream()
                .map(this::mapToMenuItemResponse)
                .collect(Collectors.toList());
    }

    // Get menu items by category
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getMenuItemsByCategory(Long restaurantId, String category) {
        return menuItemRepository.findByRestaurantIdAndCategory(restaurantId, category)
                .stream()
                .map(this::mapToMenuItemResponse)
                .collect(Collectors.toList());
    }

    // Get vegetarian items
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getVegetarianItems(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndIsVegetarianTrue(restaurantId)
                .stream()
                .map(this::mapToMenuItemResponse)
                .collect(Collectors.toList());
    }

    // Get menu item by ID
    @Transactional(readOnly = true)
    public MenuItemResponse getMenuItemById(Long id) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));
        return mapToMenuItemResponse(menuItem);
    }

    // Get categories for a restaurant
    @Transactional(readOnly = true)
    public List<String> getCategoriesByRestaurant(Long restaurantId) {
        return menuItemRepository.findCategoriesByRestaurantId(restaurantId);
    }

    // Create menu item (Restaurant Admin only)
    @Transactional
    public MenuItemResponse createMenuItem(Long restaurantId, MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        User currentUser = userService.getCurrentUser();

        // Check if current user owns the restaurant
        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to add menu items to this restaurant");
        }

        MenuItem menuItem = MenuItem.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .isAvailable(request.getIsAvailable())
                .isVegetarian(request.getIsVegetarian())
                .build();

        MenuItem savedMenuItem = menuItemRepository.save(menuItem);
        return mapToMenuItemResponse(savedMenuItem);
    }

    // Update menu item
    @Transactional
    public MenuItemResponse updateMenuItem(Long restaurantId, Long menuItemId, MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        MenuItem menuItem = menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", menuItemId));

        User currentUser = userService.getCurrentUser();

        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to update this menu item");
        }

        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setCategory(request.getCategory());
        menuItem.setImageUrl(request.getImageUrl());
        menuItem.setIsAvailable(request.getIsAvailable());
        menuItem.setIsVegetarian(request.getIsVegetarian());

        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        return mapToMenuItemResponse(updatedMenuItem);
    }

    // Delete menu item
    @Transactional
    public void deleteMenuItem(Long restaurantId, Long menuItemId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", "id", restaurantId));

        MenuItem menuItem = menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", menuItemId));

        User currentUser = userService.getCurrentUser();

        if (!restaurant.getOwner().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You don't have permission to delete this menu item");
        }

        menuItemRepository.delete(menuItem);
    }

    // Map MenuItem to MenuItemResponse
    private MenuItemResponse mapToMenuItemResponse(MenuItem menuItem) {
        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .restaurantId(menuItem.getRestaurant().getId())
                .restaurantName(menuItem.getRestaurant().getName())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .price(menuItem.getPrice())
                .category(menuItem.getCategory())
                .imageUrl(menuItem.getImageUrl())
                .isAvailable(menuItem.getIsAvailable())
                .isVegetarian(menuItem.getIsVegetarian())
                .createdAt(menuItem.getCreatedAt())
                .updatedAt(menuItem.getUpdatedAt())
                .build();
    }
    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAllMenuItemsByRestaurant(Long restaurantId) {
        return menuItemRepository.findAllByRestaurantIdWithRestaurant(restaurantId)
                .stream()
                .map(this::mapToMenuItemResponse)  // never return raw entities
                .collect(Collectors.toList());
    }
}
