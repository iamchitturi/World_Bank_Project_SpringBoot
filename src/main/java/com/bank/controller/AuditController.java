package com.bank.controller;

import com.bank.api.ApiResponse;
import com.bank.entity.AuditLog;
import com.bank.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
@Tag(name = "Audit", description = "View audit trail (admin only)")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    public AuditController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @Operation(summary = "Recent audit logs", description = "Get audit log entries with pagination")
    public ApiResponse<Page<AuditLog>> recentLogs(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.<Page<AuditLog>>builder()
                .success(true)
                .message("Audit logs fetched")
                .data(auditLogRepository.findAll(PageRequest.of(page, size, org.springframework.data.domain.Sort.by("timestamp").descending())))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
