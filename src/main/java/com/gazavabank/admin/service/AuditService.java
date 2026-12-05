package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.AuditLog;
import com.gazavabank.admin.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void log(String adminUsername, String targetService, String action, String targetId, String details) {
        AuditLog entry = AuditLog.builder()
                .adminUsername(adminUsername)
                .targetService(targetService)
                .action(action)
                .targetId(targetId)
                .details(details)
                .createdAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getAll() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getByService(String targetService) {
        return auditLogRepository.findByTargetServiceOrderByCreatedAtDesc(targetService);
    }
}
