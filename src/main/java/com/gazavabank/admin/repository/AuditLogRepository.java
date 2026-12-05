package com.gazavabank.admin.repository;

import com.gazavabank.admin.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByTargetServiceOrderByCreatedAtDesc(String targetService);

    List<AuditLog> findAllByOrderByCreatedAtDesc();
}
