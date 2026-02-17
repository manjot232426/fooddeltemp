package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.event.*;
import com.fooddelivery.restaurant.security.UserPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KafkaEventPublisher {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${kafka.topic.restaurant-events:restaurant-events}")
    private String topic;
    
    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    
    // Restaurant Events
    
    public void publishRestaurantCreated(Restaurant restaurant) {
        try {
            RestaurantEvent.RestaurantEventData data = new RestaurantEvent.RestaurantEventData();
            data.setRestaurantId(restaurant.getId());
            data.setName(restaurant.getName());
            data.setDescription(restaurant.getDescription());
            data.setAddress(restaurant.getAddress());
            data.setPhone(restaurant.getPhone());
            data.setOwnerId(restaurant.getOwnerId());
            data.setActive(restaurant.getActive());
            
            RestaurantEvent event = new RestaurantEvent(
                EventType.RESTAURANT_CREATED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published RESTAURANT_CREATED event for restaurant ID: {}", restaurant.getId());
        } catch (Exception e) {
            log.error("Failed to publish RESTAURANT_CREATED event", e);
        }
    }
    
    public void publishRestaurantUpdated(Restaurant restaurant, String oldName, String oldDescription) {
        try {
            RestaurantEvent.RestaurantEventData data = new RestaurantEvent.RestaurantEventData();
            data.setRestaurantId(restaurant.getId());
            data.setName(restaurant.getName());
            data.setDescription(restaurant.getDescription());
            data.setAddress(restaurant.getAddress());
            data.setPhone(restaurant.getPhone());
            data.setOwnerId(restaurant.getOwnerId());
            data.setActive(restaurant.getActive());
            data.setOldName(oldName);
            data.setOldDescription(oldDescription);
            
            RestaurantEvent event = new RestaurantEvent(
                EventType.RESTAURANT_UPDATED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published RESTAURANT_UPDATED event for restaurant ID: {}", restaurant.getId());
        } catch (Exception e) {
            log.error("Failed to publish RESTAURANT_UPDATED event", e);
        }
    }
    
    public void publishRestaurantDeleted(Restaurant restaurant) {
        try {
            RestaurantEvent.RestaurantEventData data = new RestaurantEvent.RestaurantEventData();
            data.setRestaurantId(restaurant.getId());
            data.setName(restaurant.getName());
            data.setOwnerId(restaurant.getOwnerId());
            
            RestaurantEvent event = new RestaurantEvent(
                EventType.RESTAURANT_DELETED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published RESTAURANT_DELETED event for restaurant ID: {}", restaurant.getId());
        } catch (Exception e) {
            log.error("Failed to publish RESTAURANT_DELETED event", e);
        }
    }
    
    public void publishRestaurantStatusChanged(Restaurant restaurant, Boolean oldStatus) {
        try {
            RestaurantEvent.RestaurantEventData data = new RestaurantEvent.RestaurantEventData();
            data.setRestaurantId(restaurant.getId());
            data.setName(restaurant.getName());
            data.setActive(restaurant.getActive());
            data.setOldActive(oldStatus);
            
            RestaurantEvent event = new RestaurantEvent(
                EventType.RESTAURANT_STATUS_CHANGED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published RESTAURANT_STATUS_CHANGED event for restaurant ID: {}", restaurant.getId());
        } catch (Exception e) {
            log.error("Failed to publish RESTAURANT_STATUS_CHANGED event", e);
        }
    }
    
    // Menu Item Events
    
    public void publishMenuItemCreated(MenuItem menuItem) {
        try {
            MenuItemEvent.MenuItemEventData data = new MenuItemEvent.MenuItemEventData();
            data.setMenuItemId(menuItem.getId());
            data.setRestaurantId(menuItem.getRestaurantId());
            data.setName(menuItem.getName());
            data.setDescription(menuItem.getDescription());
            data.setPrice(menuItem.getPrice());
            data.setCategory(menuItem.getCategory());
            data.setAvailable(menuItem.getAvailable());
            
            MenuItemEvent event = new MenuItemEvent(
                EventType.MENU_ITEM_CREATED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published MENU_ITEM_CREATED event for menu item ID: {}", menuItem.getId());
        } catch (Exception e) {
            log.error("Failed to publish MENU_ITEM_CREATED event", e);
        }
    }
    
    public void publishMenuItemUpdated(MenuItem menuItem, String oldName, java.math.BigDecimal oldPrice) {
        try {
            MenuItemEvent.MenuItemEventData data = new MenuItemEvent.MenuItemEventData();
            data.setMenuItemId(menuItem.getId());
            data.setRestaurantId(menuItem.getRestaurantId());
            data.setName(menuItem.getName());
            data.setDescription(menuItem.getDescription());
            data.setPrice(menuItem.getPrice());
            data.setCategory(menuItem.getCategory());
            data.setAvailable(menuItem.getAvailable());
            data.setOldName(oldName);
            data.setOldPrice(oldPrice);
            
            MenuItemEvent event = new MenuItemEvent(
                EventType.MENU_ITEM_UPDATED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published MENU_ITEM_UPDATED event for menu item ID: {}", menuItem.getId());
        } catch (Exception e) {
            log.error("Failed to publish MENU_ITEM_UPDATED event", e);
        }
    }
    
    public void publishMenuItemDeleted(MenuItem menuItem) {
        try {
            MenuItemEvent.MenuItemEventData data = new MenuItemEvent.MenuItemEventData();
            data.setMenuItemId(menuItem.getId());
            data.setRestaurantId(menuItem.getRestaurantId());
            data.setName(menuItem.getName());
            
            MenuItemEvent event = new MenuItemEvent(
                EventType.MENU_ITEM_DELETED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published MENU_ITEM_DELETED event for menu item ID: {}", menuItem.getId());
        } catch (Exception e) {
            log.error("Failed to publish MENU_ITEM_DELETED event", e);
        }
    }
    
    public void publishMenuItemStatusChanged(MenuItem menuItem, Boolean oldStatus) {
        try {
            MenuItemEvent.MenuItemEventData data = new MenuItemEvent.MenuItemEventData();
            data.setMenuItemId(menuItem.getId());
            data.setRestaurantId(menuItem.getRestaurantId());
            data.setName(menuItem.getName());
            data.setAvailable(menuItem.getAvailable());
            data.setOldAvailable(oldStatus);
            
            MenuItemEvent event = new MenuItemEvent(
                EventType.MENU_ITEM_STATUS_CHANGED,
                data,
                getEventMetadata()
            );
            
            kafkaTemplate.send(topic, event);
            log.info("Published MENU_ITEM_STATUS_CHANGED event for menu item ID: {}", menuItem.getId());
        } catch (Exception e) {
            log.error("Failed to publish MENU_ITEM_STATUS_CHANGED event", e);
        }
    }
    
    private EventMetadata getEventMetadata() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
                return new EventMetadata(
                    userPrincipal.getUserId(),
                    userPrincipal.getRole(),
                    "unknown" // IP address can be added later
                );
            }
        } catch (Exception e) {
            log.warn("Failed to get user metadata", e);
        }
        return new EventMetadata(null, "SYSTEM", "unknown");
    }
}
