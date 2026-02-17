package com.fooddel.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTemplateRequest {
    
    @NotBlank(message = "Template name is required")
    private String name;
    
    private String subject;
    
    @NotBlank(message = "Template body is required")
    private String body;
    
    @NotBlank(message = "Template type is required")
    private String templateType; // EMAIL, SMS, PUSH
    
    private List<String> variables; // List of variable names used in template
}
