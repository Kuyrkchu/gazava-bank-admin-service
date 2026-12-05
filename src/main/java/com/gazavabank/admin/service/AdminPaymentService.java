package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.FlaggedPayment;
import com.gazavabank.admin.entity.PaymentReviewStatus;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.exception.NotFoundException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.PaymentCommandEvent;
import com.gazavabank.admin.kafka.event.PaymentFlaggedEvent;
import com.gazavabank.admin.repository.FlaggedPaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminPaymentService {

    private static final String SERVICE_NAME = "PaymentService";

    private final FlaggedPaymentRepository paymentRepository;
    private final AdminEventProducer eventProducer;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<FlaggedPayment> getPayments(PaymentReviewStatus status) {
        return status != null
                ? paymentRepository.findByStatusOrderByCreatedAtDesc(status)
                : paymentRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public FlaggedPayment reviewPayment(Long paymentId, boolean approve, String comment, String adminUsername) {
        FlaggedPayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new NotFoundException("Flagged payment not found: " + paymentId));

        if (payment.getStatus() != PaymentReviewStatus.FLAGGED) {
            throw new ConflictException("Payment " + paymentId + " already reviewed with status " + payment.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        PaymentReviewStatus targetStatus = approve ? PaymentReviewStatus.APPROVED : PaymentReviewStatus.CANCELLED;
        payment.setStatus(targetStatus);
        payment.setReviewedBy(adminUsername);
        payment.setReviewedAt(now);

        FlaggedPayment saved = paymentRepository.save(payment);
        String action = approve ? "APPROVE" : "CANCEL";
        eventProducer.sendPaymentCommand(new PaymentCommandEvent(paymentId, action, comment, adminUsername, now));
        auditService.log(adminUsername, SERVICE_NAME, "PAYMENT_" + action, String.valueOf(paymentId), comment);
        return saved;
    }

    @Transactional
    public void registerFlaggedPayment(PaymentFlaggedEvent event) {
        if (paymentRepository.existsById(event.paymentId())) {
            return;
        }
        FlaggedPayment payment = FlaggedPayment.builder()
                .id(event.paymentId())
                .fromUserId(event.fromUserId())
                .toUserId(event.toUserId())
                .amount(event.amount())
                .currency(event.currency())
                .reason(event.reason())
                .status(PaymentReviewStatus.FLAGGED)
                .createdAt(LocalDateTime.now())
                .build();
        paymentRepository.save(payment);
    }
}
