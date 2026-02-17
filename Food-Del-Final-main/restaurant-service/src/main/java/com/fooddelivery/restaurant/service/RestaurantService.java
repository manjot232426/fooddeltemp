package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.dto.RestaurantRequestDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.exception.ForbiddenException;
import com.fooddelivery.restaurant.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant.mapper.RestaurantMapper;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.restaurant.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final RestaurantMapper restaurantMapper;
    private final KafkaEventPublisher kafkaEventPublisher;
    
    public RestaurantService(RestaurantRepository restaurantRepository, 
                           RestaurantMapper restaurantMapper,
                           KafkaEventPublisher kafkaEventPublisher) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantMapper = restaurantMapper;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }
    
    @Transactional
    public RestaurantResponseDto createRestaurant(RestaurantRequestDto requestDto) {
        // Verify user is OWNER role
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required to create restaurant");
        }
        
        if (!UserContext.isOwner() && !UserContext.isAdmin()) {
            throw new ForbiddenException("Only users with OWNER role can create restaurants");
        }
        
        // Set ownerId from current user
        Long ownerId = UserContext.getCurrentUserId();
        
        Restaurant restaurant = restaurantMapper.toEntity(requestDto);
        restaurant.setOwnerId(ownerId);
        restaurant.setActive(true);
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        // Publish Kafka event
        kafkaEventPublisher.publishRestaurantCreated(savedRestaurant);
        
        return restaurantMapper.toDto(savedRestaurant);
    }
    
    @Transactional
    public RestaurantResponseDto updateRestaurant(Long id, RestaurantRequestDto requestDto) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to update this restaurant");
        }
        
        String oldName = restaurant.getName();
        String oldDescription = restaurant.getDescription();
        
        restaurantMapper.updateEntityFromDto(requestDto, restaurant);
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        
        // Publish Kafka event
        kafkaEventPublisher.publishRestaurantUpdated(updatedRestaurant, oldName, oldDescription);
        
        return restaurantMapper.toDto(updatedRestaurant);
    }
    
    @Transactional
    public void deleteRestaurant(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to delete this restaurant");
        }
        
        // Publish Kafka event before deletion
        kafkaEventPublisher.publishRestaurantDeleted(restaurant);
        
        restaurantRepository.delete(restaurant);
    }
    
    @Transactional
    public RestaurantResponseDto updateRestaurantStatus(Long id, Boolean active) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to change restaurant status");
        }
        
        Boolean oldStatus = restaurant.getActive();
        restaurant.setActive(active);
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        
        // Publish Kafka event
        kafkaEventPublisher.publishRestaurantStatusChanged(updatedRestaurant, oldStatus);
        
        return restaurantMapper.toDto(updatedRestaurant);
    }
    
    public RestaurantResponseDto getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        
        return restaurantMapper.toDto(restaurant);
    }
    
    public List<RestaurantResponseDto> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
            .map(restaurantMapper::toDto)
            .collect(Collectors.toList());
    }
    
    public List<RestaurantResponseDto> getRestaurantsByOwner(Long ownerId) {
        return restaurantRepository.findByOwnerId(ownerId).stream()
            .map(restaurantMapper::toDto)
            .collect(Collectors.toList());
    }
}
