package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.CreditApplication;
import com.gazavabank.admin.entity.CreditStatus;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.exception.NotFoundException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.CreditDecisionEvent;
import com.gazavabank.admin.kafka.event.CreditRequestedEvent;
import com.gazavabank.admin.repository.CreditApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminCreditService {

    private static final String SERVICE_NAME = "CreditService";

    private final CreditApplicationRepository creditRepository;
    private final AdminEventProducer eventProducer;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<CreditApplication> getCredits(CreditStatus status) {
        return status != null
                ? creditRepository.findByStatusOrderByCreatedAtDesc(status)
                : creditRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public CreditApplication getCredit(Long creditId) {
        return findCreditOrThrow(creditId);
    }

    @Transactional
    public CreditApplication decide(Long creditId, boolean approved, String comment, String adminUsername) {
        CreditApplication credit = findCreditOrThrow(creditId);
        if (credit.getStatus() != CreditStatus.PENDING) {
            throw new ConflictException("Credit " + creditId + " already processed with status " + credit.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();
        CreditStatus targetStatus = approved ? CreditStatus.APPROVED : CreditStatus.REJECTED;
        credit.setStatus(targetStatus);
        credit.setAdminComment(comment);
        credit.setDecidedAt(now);

        CreditApplication saved = creditRepository.save(credit);
        eventProducer.sendCreditDecision(new CreditDecisionEvent(
                creditId,
                saved.getUserId(),
                targetStatus.name(),
                comment,
                adminUsername,
                now
        ));
        auditService.log(adminUsername, SERVICE_NAME, "CREDIT_" + targetStatus.name(), String.valueOf(creditId), comment);
        return saved;
    }

    @Transactional
    public void registerPendingCredit(CreditRequestedEvent event) {
        if (creditRepository.existsById(event.creditId())) {
            return;
        }
        CreditApplication application = CreditApplication.builder()
                .id(event.creditId())
                .userId(event.userId())
                .amount(event.amount())
                .termMonths(event.termMonths())
                .interestRate(event.interestRate())
                .status(CreditStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        creditRepository.save(application);
    }

    private CreditApplication findCreditOrThrow(Long creditId) {
        return creditRepository.findById(creditId)
                .orElseThrow(() -> new NotFoundException("Credit application not found: " + creditId));
    }
}
