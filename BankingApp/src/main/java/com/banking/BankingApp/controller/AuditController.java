package com.banking.BankingApp.controller;

import com.banking.BankingApp.model.AuditLog;
import com.banking.BankingApp.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getAllLogs() {
        return ResponseEntity.ok(auditService.getAllLogs());
    }

    @GetMapping("/my-logs")
    public ResponseEntity<List<AuditLog>> getMyLogs(@RequestParam String username) {
        return ResponseEntity.ok(auditService.getLogsByUser(username));
    }
}