package com.fooddelivery.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceHealthResponse {
    private String serviceName;
    private String status;
    private String url;
    private Integer instanceCount;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SystemHealthResponse {
        private String overallStatus;
        private Integer totalServices;
        private Integer healthyServices;
        private Integer unhealthyServices;
        private List<ServiceHealthResponse> services;
    }
}
