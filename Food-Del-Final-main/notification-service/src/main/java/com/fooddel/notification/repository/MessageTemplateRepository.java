package com.fooddel.notification.repository;

import com.fooddel.notification.entity.MessageTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageTemplateRepository extends JpaRepository<MessageTemplate, Long> {
    
    List<MessageTemplate> findByTemplateType(String templateType);
}
