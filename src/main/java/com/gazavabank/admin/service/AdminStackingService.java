package com.gazavabank.admin.service;

import com.gazavabank.admin.dto.StackingPlanRequest;
import com.gazavabank.admin.entity.StackingPlan;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.exception.NotFoundException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.StackingPlanCommandEvent;
import com.gazavabank.admin.repository.StackingPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminStackingService {

    private static final String SERVICE_NAME = "StackingService";

    private final StackingPlanRepository planRepository;
    private final AdminEventProducer eventProducer;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<StackingPlan> getPlans() {
        return planRepository.findAll();
    }

    @Transactional
    public StackingPlan createPlan(StackingPlanRequest request, String adminUsername) {
        if (planRepository.existsByName(request.name())) {
            throw new ConflictException("Stacking plan with name '" + request.name() + "' already exists");
        }

        LocalDateTime now = LocalDateTime.now();
        StackingPlan plan = StackingPlan.builder()
                .name(request.name())
                .annualRate(request.annualRate())
                .minAmount(request.minAmount())
                .lockDays(request.lockDays())
                .active(request.active() == null || request.active())
                .updatedAt(now)
                .build();

        StackingPlan saved = planRepository.save(plan);
        publishAndAudit(saved, "CREATE_PLAN", adminUsername, now);
        return saved;
    }

    @Transactional
    public StackingPlan updatePlan(Long planId, StackingPlanRequest request, String adminUsername) {
        StackingPlan plan = findPlanOrThrow(planId);
        planRepository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(planId))
                .ifPresent(existing -> {
                    throw new ConflictException("Stacking plan with name '" + request.name() + "' already exists");
                });

        LocalDateTime now = LocalDateTime.now();
        plan.setName(request.name());
        plan.setAnnualRate(request.annualRate());
        plan.setMinAmount(request.minAmount());
        plan.setLockDays(request.lockDays());
        if (request.active() != null) {
            plan.setActive(request.active());
        }
        plan.setUpdatedAt(now);

        StackingPlan saved = planRepository.save(plan);
        publishAndAudit(saved, "UPDATE_PLAN", adminUsername, now);
        return saved;
    }

    @Transactional
    public StackingPlan togglePlan(Long planId, boolean active, String adminUsername) {
        StackingPlan plan = findPlanOrThrow(planId);
        LocalDateTime now = LocalDateTime.now();
        plan.setActive(active);
        plan.setUpdatedAt(now);

        StackingPlan saved = planRepository.save(plan);
        publishAndAudit(saved, active ? "ACTIVATE_PLAN" : "DEACTIVATE_PLAN", adminUsername, now);
        return saved;
    }

    private StackingPlan findPlanOrThrow(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new NotFoundException("Stacking plan not found: " + planId));
    }

    private void publishAndAudit(StackingPlan plan, String action, String adminUsername, LocalDateTime now) {
        eventProducer.sendStackingCommand(new StackingPlanCommandEvent(
                plan.getId(),
                plan.getName(),
                plan.getAnnualRate(),
                plan.getMinAmount(),
                plan.getLockDays(),
                plan.isActive(),
                action,
                now
        ));
        auditService.log(
                adminUsername,
                SERVICE_NAME,
                action,
                String.valueOf(plan.getId()),
                "name=" + plan.getName() + ", rate=" + plan.getAnnualRate() + "%, active=" + plan.isActive()
        );
    }
}
