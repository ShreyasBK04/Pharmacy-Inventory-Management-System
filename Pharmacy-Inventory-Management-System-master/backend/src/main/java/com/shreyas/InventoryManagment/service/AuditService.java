package com.shreyas.InventoryManagment.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.shreyas.InventoryManagment.Repository.AuditEventRepository;
import com.shreyas.InventoryManagment.entity.AuditEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AuditService {

    @Autowired
    private AuditEventRepository auditRepo;

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Async
    public void log(String actor, String action, String entityType,
                    Integer entityId, String description,
                    Object oldValue, Object newValue) {
        try {
            AuditEvent event = AuditEvent.builder()
                    .actorUsername(actor != null ? actor : "system")
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .description(description)
                    .oldValue(toJson(oldValue))
                    .newValue(toJson(newValue))
                    .build();

            auditRepo.save(event);
        } catch (Exception e) {
            // Audit failure must never break the main transaction
            log.error("Failed to write audit event [{} {}#{}]: {}", action, entityType, entityId, e.getMessage());
        }
    }

    public void log(String actor, String action, String entityType,
                    Integer entityId, String description) {
        log(actor, action, entityType, entityId, description, null, null);
    }

    public Page<AuditEvent> search(String actor, String action, String entityType,
                                   LocalDateTime from, LocalDateTime to, Pageable pageable) {
        return auditRepo.search(
                blankToNull(actor),
                blankToNull(action),
                blankToNull(entityType),
                from, to, pageable);
    }


    private String toJson(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String s) return s;
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return obj.toString();
        }
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}