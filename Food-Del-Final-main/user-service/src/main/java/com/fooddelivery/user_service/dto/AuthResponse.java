/*package com.fooddelivery.user_service.dto;

import com.fooddelivery.user_service.Role;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String token; 
    private String tokenType;
    private long expiresIn;
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String message; // e.g., "Login successful"
    // Later we’ll add: private String token; // when JWT is implemented
}
*/
package com.fooddelivery.user_service.dto;

import com.fooddelivery.user_service.Role;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String message;
    private String token;
    private long expiresInMs;
}