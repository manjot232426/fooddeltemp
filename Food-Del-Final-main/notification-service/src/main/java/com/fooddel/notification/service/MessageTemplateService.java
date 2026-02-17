package com.fooddel.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddel.notification.dto.CreateTemplateRequest;
import com.fooddel.notification.dto.TemplateResponse;
import com.fooddel.notification.entity.MessageTemplate;
import com.fooddel.notification.repository.MessageTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageTemplateService {

    private final MessageTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public TemplateResponse createTemplate(CreateTemplateRequest request) {
        log.info("Creating message template: {}", request.getName());
        
        MessageTemplate template = new MessageTemplate();
        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        template.setTemplateType(request.getTemplateType());
        
        try {
            template.setVariables(objectMapper.writeValueAsString(request.getVariables()));
        } catch (JsonProcessingException e) {
            log.error("Error serializing variables", e);
            template.setVariables("[]");
        }
        
        MessageTemplate saved = templateRepository.save(template);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TemplateResponse> getAllTemplates() {
        return templateRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TemplateResponse getTemplateById(Long id) {
        MessageTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found with id: " + id));
        return mapToResponse(template);
    }

    @Transactional
    public TemplateResponse updateTemplate(Long id, CreateTemplateRequest request) {
        log.info("Updating template: {}", id);
        
        MessageTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found with id: " + id));
        
        template.setName(request.getName());
        template.setSubject(request.getSubject());
        template.setBody(request.getBody());
        template.setTemplateType(request.getTemplateType());
        
        try {
            template.setVariables(objectMapper.writeValueAsString(request.getVariables()));
        } catch (JsonProcessingException e) {
            log.error("Error serializing variables", e);
        }
        
        MessageTemplate updated = templateRepository.save(template);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteTemplate(Long id) {
        log.info("Deleting template: {}", id);
        templateRepository.deleteById(id);
    }

    public String renderTemplate(String templateBody, Map<String, String> variables) {
        String rendered = templateBody;
        
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            rendered = rendered.replace(placeholder, entry.getValue());
        }
        
        return rendered;
    }

    public String previewTemplate(Long templateId, Map<String, String> sampleData) {
        MessageTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found with id: " + templateId));
        
        return renderTemplate(template.getBody(), sampleData);
    }

    private TemplateResponse mapToResponse(MessageTemplate template) {
        TemplateResponse response = new TemplateResponse();
        response.setId(template.getId());
        response.setName(template.getName());
        response.setSubject(template.getSubject());
        response.setBody(template.getBody());
        response.setTemplateType(template.getTemplateType());
        response.setCreatedAt(template.getCreatedAt());
        response.setUpdatedAt(template.getUpdatedAt());
        
        try {
            List<String> variables = objectMapper.readValue(
                    template.getVariables(), 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
            );
            response.setVariables(variables);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing variables", e);
            response.setVariables(List.of());
        }
        
        return response;
    }
}
