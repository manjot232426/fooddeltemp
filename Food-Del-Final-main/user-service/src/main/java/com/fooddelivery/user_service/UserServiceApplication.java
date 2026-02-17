package com.fooddelivery.user_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
                                    
@SpringBootApplication(scanBasePackages = "com.fooddelivery.user_service")
@EnableDiscoveryClient
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println(">>> Application started. Base scan: com.fooddelivery.user_service <<<");
    }
}
