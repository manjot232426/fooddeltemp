package com.fooddelivery.restaurant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to extract user information from API Gateway headers
 * and populate UserContext for the request
 */
@Component
@Order(1)
@Slf4j
public class UserContextFilter extends OncePerRequestFilter {
    
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_EMAIL_HEADER = "X-User-Email";
    private static final String USER_ROLE_HEADER = "X-User-Role";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract user information from headers
            String userIdStr = request.getHeader(USER_ID_HEADER);
            String email = request.getHeader(USER_EMAIL_HEADER);
            String role = request.getHeader(USER_ROLE_HEADER);
            
            // If user information is present, populate context
            if (userIdStr != null && email != null && role != null) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    UserContext context = new UserContext(userId, email, role);
                    UserContext.setContext(context);
                    
                    log.debug("User context set - ID: {}, Email: {}, Role: {}", userId, email, role);
                } catch (NumberFormatException e) {
                    log.warn("Invalid user ID format: {}", userIdStr);
                }
            } else {
                log.debug("No user context headers found in request");
            }
            
            // Continue filter chain
            filterChain.doFilter(request, response);
            
        } finally {
            // Always clear context after request
            UserContext.clear();
        }
    }
}
