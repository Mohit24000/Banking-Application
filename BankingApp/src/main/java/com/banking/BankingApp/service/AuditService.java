package com.banking.BankingApp.service;

import com.banking.BankingApp.model.AuditLog;
import com.banking.BankingApp.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditRepository auditRepository;

    public void log(String username, String action, String entityType,
                    String entityId, String details) {
        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);

        auditRepository.save(log);
    }

    public List<AuditLog> getLogsByUser(String username) {
        return auditRepository.findByUsername(username);
    }

    public List<AuditLog> getAllLogs() {
        return auditRepository.findAll();
    }
}