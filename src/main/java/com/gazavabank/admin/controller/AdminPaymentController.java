package com.gazavabank.admin.controller;

import com.gazavabank.admin.dto.PaymentDecisionRequest;
import com.gazavabank.admin.entity.FlaggedPayment;
import com.gazavabank.admin.entity.PaymentReviewStatus;
import com.gazavabank.admin.service.AdminPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final AdminPaymentService paymentService;

    @GetMapping
    public List<FlaggedPayment> getPayments(@RequestParam(required = false) PaymentReviewStatus status) {
        return paymentService.getPayments(status);
    }

    @PostMapping("/{id}/review")
    public FlaggedPayment reviewPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentDecisionRequest request,
            Principal principal
    ) {
        return paymentService.reviewPayment(id, request.approve(), request.comment(), principal.getName());
    }
}
