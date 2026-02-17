package com.fooddelivery.restaurant.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thread-local storage for current user information
 * Populated by UserContextFilter from API Gateway headers
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserContext {
    
    private static final ThreadLocal<UserContext> contextHolder = new ThreadLocal<>();
    
    private Long userId;
    private String email;
    private String role;
    
    /**
     * Set current user context
     */
    public static void setContext(UserContext context) {
        contextHolder.set(context);
    }
    
    /**
     * Get current user context
     */
    public static UserContext getContext() {
        UserContext context = contextHolder.get();
        if (context == null) {
            throw new IllegalStateException("No user context available. Request may not have been authenticated.");
        }
        return context;
    }
    
    /**
     * Clear current user context
     */
    public static void clear() {
        contextHolder.remove();
    }
    
    /**
     * Check if current user context exists
     */
    public static boolean hasContext() {
        return contextHolder.get() != null;
    }
    
    /**
     * Get current user ID
     */
    public static Long getCurrentUserId() {
        return getContext().getUserId();
    }
    
    /**
     * Get current user email
     */
    public static String getCurrentUserEmail() {
        return getContext().getEmail();
    }
    
    /**
     * Get current user role
     */
    public static String getCurrentUserRole() {
        return getContext().getRole();
    }
    
    /**
     * Check if current user is admin
     */
    public static boolean isAdmin() {
        return hasContext() && "ADMIN".equals(getContext().getRole());
    }
    
    /**
     * Check if current user is owner
     */
    public static boolean isOwner() {
        return hasContext() && "OWNER".equals(getContext().getRole());
    }
}
