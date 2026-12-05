package com.gazavabank.admin.repository;

import com.gazavabank.admin.entity.FlaggedPayment;
import com.gazavabank.admin.entity.PaymentReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlaggedPaymentRepository extends JpaRepository<FlaggedPayment, Long> {

    List<FlaggedPayment> findByStatusOrderByCreatedAtDesc(PaymentReviewStatus status);

    List<FlaggedPayment> findAllByOrderByCreatedAtDesc();
}
