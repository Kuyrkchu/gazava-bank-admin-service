package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.CreditApplication;
import com.gazavabank.admin.entity.CreditStatus;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.CreditDecisionEvent;
import com.gazavabank.admin.kafka.event.CreditRequestedEvent;
import com.gazavabank.admin.repository.CreditApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminCreditServiceTest {

    @Mock
    private CreditApplicationRepository creditRepository;

    @Mock
    private AdminEventProducer eventProducer;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AdminCreditService creditService;

    @Test
    void decideApprovesPendingCreditAndPublishesEvent() {
        CreditApplication pending = CreditApplication.builder()
                .id(101L)
                .userId(5L)
                .amount(new BigDecimal("150000.00"))
                .termMonths(24)
                .interestRate(new BigDecimal("14.50"))
                .status(CreditStatus.PENDING)
                .build();

        when(creditRepository.findById(101L)).thenReturn(Optional.of(pending));
        when(creditRepository.save(any(CreditApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        CreditApplication result = creditService.decide(101L, true, "Scoring ok", "admin");

        assertThat(result.getStatus()).isEqualTo(CreditStatus.APPROVED);
        assertThat(result.getAdminComment()).isEqualTo("Scoring ok");
        assertThat(result.getDecidedAt()).isNotNull();

        ArgumentCaptor<CreditDecisionEvent> eventCaptor = ArgumentCaptor.forClass(CreditDecisionEvent.class);
        verify(eventProducer).sendCreditDecision(eventCaptor.capture());
        assertThat(eventCaptor.getValue().creditId()).isEqualTo(101L);
        assertThat(eventCaptor.getValue().decision()).isEqualTo("APPROVED");
        verify(auditService).log("admin", "CreditService", "CREDIT_APPROVED", "101", "Scoring ok");
    }

    @Test
    void decideRejectsPendingCreditAndPublishesEvent() {
        CreditApplication pending = CreditApplication.builder()
                .id(102L)
                .userId(7L)
                .status(CreditStatus.PENDING)
                .build();

        when(creditRepository.findById(102L)).thenReturn(Optional.of(pending));
        when(creditRepository.save(any(CreditApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        CreditApplication result = creditService.decide(102L, false, "High debt load", "admin");

        assertThat(result.getStatus()).isEqualTo(CreditStatus.REJECTED);

        ArgumentCaptor<CreditDecisionEvent> eventCaptor = ArgumentCaptor.forClass(CreditDecisionEvent.class);
        verify(eventProducer).sendCreditDecision(eventCaptor.capture());
        assertThat(eventCaptor.getValue().decision()).isEqualTo("REJECTED");
        verify(auditService).log("admin", "CreditService", "CREDIT_REJECTED", "102", "High debt load");
    }

    @Test
    void decideThrowsConflictIfAlreadyProcessed() {
        CreditApplication approved = CreditApplication.builder()
                .id(103L)
                .userId(9L)
                .status(CreditStatus.APPROVED)
                .build();

        when(creditRepository.findById(103L)).thenReturn(Optional.of(approved));

        assertThatThrownBy(() -> creditService.decide(103L, false, "Too late", "admin"))
                .isInstanceOf(ConflictException.class);

        verify(creditRepository, never()).save(any());
        verify(eventProducer, never()).sendCreditDecision(any());
    }

    @Test
    void registerPendingCreditIsIdempotent() {
        CreditRequestedEvent event = new CreditRequestedEvent(
                200L, 11L, new BigDecimal("50000.00"), 12, new BigDecimal("12.00")
        );
        when(creditRepository.existsById(200L)).thenReturn(true);

        creditService.registerPendingCredit(event);

        verify(creditRepository, never()).save(any());
    }
}
