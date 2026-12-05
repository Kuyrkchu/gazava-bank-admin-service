package com.gazavabank.admin.controller;

import com.gazavabank.admin.entity.AuditLog;
import com.gazavabank.admin.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public List<AuditLog> getAuditLogs(@RequestParam(required = false) String service) {
        return service != null ? auditService.getByService(service) : auditService.getAll();
    }
}
