package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.dto.MenuItemRequestDto;
import com.fooddelivery.restaurant.dto.MenuItemResponseDto;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.exception.ForbiddenException;
import com.fooddelivery.restaurant.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant.mapper.MenuItemMapper;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.restaurant.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuItemService {
    
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemMapper menuItemMapper;
    private final KafkaEventPublisher kafkaEventPublisher;
    
    public MenuItemService(MenuItemRepository menuItemRepository,
                          RestaurantRepository restaurantRepository,
                          MenuItemMapper menuItemMapper,
                          KafkaEventPublisher kafkaEventPublisher) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemMapper = menuItemMapper;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }
    
    @Transactional
    public MenuItemResponseDto addMenuItem(Long restaurantId, MenuItemRequestDto requestDto) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to add menu items to this restaurant");
        }
        
        MenuItem menuItem = menuItemMapper.toEntity(requestDto, restaurantId);
        menuItem.setAvailable(true);
        
        MenuItem savedMenuItem = menuItemRepository.save(menuItem);
        
        // Publish Kafka event
        kafkaEventPublisher.publishMenuItemCreated(savedMenuItem);
        
        return menuItemMapper.toDto(savedMenuItem);
    }
    
    @Transactional
    public MenuItemResponseDto updateMenuItem(Long menuId, MenuItemRequestDto requestDto) {
        MenuItem menuItem = menuItemRepository.findById(menuId)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + menuId));
        
        Restaurant restaurant = restaurantRepository.findById(menuItem.getRestaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to update this menu item");
        }
        
        String oldName = menuItem.getName();
        java.math.BigDecimal oldPrice = menuItem.getPrice();
        
        menuItemMapper.updateEntityFromDto(requestDto, menuItem);
        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        
        // Publish Kafka event
        kafkaEventPublisher.publishMenuItemUpdated(updatedMenuItem, oldName, oldPrice);
        
        return menuItemMapper.toDto(updatedMenuItem);
    }
    
    @Transactional
    public void deleteMenuItem(Long menuId) {
        MenuItem menuItem = menuItemRepository.findById(menuId)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + menuId));
        
        Restaurant restaurant = restaurantRepository.findById(menuItem.getRestaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to delete this menu item");
        }
        
        // Publish Kafka event before deletion
        kafkaEventPublisher.publishMenuItemDeleted(menuItem);
        
        menuItemRepository.delete(menuItem);
    }
    
    @Transactional
    public MenuItemResponseDto updateMenuItemStatus(Long menuId, Boolean available) {
        MenuItem menuItem = menuItemRepository.findById(menuId)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + menuId));
        
        Restaurant restaurant = restaurantRepository.findById(menuItem.getRestaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        // Verify ownership or admin
        if (!UserContext.hasContext()) {
            throw new ForbiddenException("Authentication required");
        }
        
        Long currentUserId = UserContext.getCurrentUserId();
        boolean isAdmin = UserContext.isAdmin();
        
        if (!restaurant.getOwnerId().equals(currentUserId) && !isAdmin) {
            throw new ForbiddenException("You are not authorized to change this menu item status");
        }
        
        Boolean oldStatus = menuItem.getAvailable();
        menuItem.setAvailable(available);
        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);
        
        // Publish Kafka event
        kafkaEventPublisher.publishMenuItemStatusChanged(updatedMenuItem, oldStatus);
        
        return menuItemMapper.toDto(updatedMenuItem);
    }
    
    public MenuItemResponseDto getMenuItemById(Long menuId) {
        MenuItem menuItem = menuItemRepository.findById(menuId)
            .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + menuId));
        
        return menuItemMapper.toDto(menuItem);
    }
    
    public List<MenuItemResponseDto> getMenuItemsByRestaurant(Long restaurantId) {
        // Verify restaurant exists
        restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        
        return menuItemRepository.findByRestaurantId(restaurantId).stream()
            .map(menuItemMapper::toDto)
            .collect(Collectors.toList());
    }
}
