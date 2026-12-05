package com.gazavabank.admin.repository;

import com.gazavabank.admin.entity.CreditApplication;
import com.gazavabank.admin.entity.CreditStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditApplicationRepository extends JpaRepository<CreditApplication, Long> {

    List<CreditApplication> findByStatusOrderByCreatedAtDesc(CreditStatus status);

    List<CreditApplication> findAllByOrderByCreatedAtDesc();
}
