package com.food_ordering_backend.repository;


import com.food_ordering_backend.dto.response.MenuItemResponse;
import com.food_ordering_backend.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestaurantId(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndCategory(Long restaurantId, String category);

    Optional<MenuItem> findByIdAndRestaurantId(Long id, Long restaurantId);

    @Query("SELECT DISTINCT m.category FROM MenuItem m WHERE m.restaurant.id = :restaurantId")
    List<String> findCategoriesByRestaurantId(@Param("restaurantId") Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsVegetarianTrue(Long restaurantId);

    @Query("SELECT m FROM MenuItem m JOIN FETCH m.restaurant WHERE m.restaurant.id = :restaurantId")
    List<MenuItem> findAllByRestaurantIdWithRestaurant(@Param("restaurantId") Long restaurantId);
}