package com.fooddelivery.restaurant.mapper;

import com.fooddelivery.restaurant.dto.RestaurantRequestDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.Restaurant;
import org.springframework.stereotype.Component;

@Component
public class RestaurantMapper {
    
    public Restaurant toEntity(RestaurantRequestDto dto) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        
        // Set optional fields with defaults if not provided
        if (dto.getCuisineType() != null && !dto.getCuisineType().isEmpty()) {
            restaurant.setCuisineType(dto.getCuisineType());
        }
        if (dto.getDeliveryTime() != null) {
            restaurant.setDeliveryTime(dto.getDeliveryTime());
        }
        // Note: minimumOrder is not in the entity, imageUrl is not in the entity
        
        return restaurant;
    }
    
    public RestaurantResponseDto toDto(Restaurant restaurant) {
        return new RestaurantResponseDto(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getDescription(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOwnerId(),
            restaurant.getActive(),
            restaurant.getCuisineType(),
            restaurant.getRating(),
            restaurant.getDeliveryTime(),
            restaurant.getDeliveryFee(),
            restaurant.getStatus(),
            restaurant.getCreatedAt(),
            restaurant.getUpdatedAt()
        );
    }
    
    public void updateEntityFromDto(RestaurantRequestDto dto, Restaurant restaurant) {
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        
        // Update optional fields if provided
        if (dto.getCuisineType() != null && !dto.getCuisineType().isEmpty()) {
            restaurant.setCuisineType(dto.getCuisineType());
        }
        if (dto.getDeliveryTime() != null) {
            restaurant.setDeliveryTime(dto.getDeliveryTime());
        }
    }
}
