package com.fooddel.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateResponse {
    private Long id;
    private String name;
    private String subject;
    private String body;
    private String templateType;
    private List<String> variables;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
