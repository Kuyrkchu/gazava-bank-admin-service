package com.gazavabank.admin.controller;

import com.gazavabank.admin.dto.CreditDecisionRequest;
import com.gazavabank.admin.entity.CreditApplication;
import com.gazavabank.admin.entity.CreditStatus;
import com.gazavabank.admin.service.AdminCreditService;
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
@RequestMapping("/api/admin/credits")
@RequiredArgsConstructor
public class AdminCreditController {

    private final AdminCreditService creditService;

    @GetMapping
    public List<CreditApplication> getCredits(@RequestParam(required = false) CreditStatus status) {
        return creditService.getCredits(status);
    }

    @GetMapping("/{id}")
    public CreditApplication getCredit(@PathVariable Long id) {
        return creditService.getCredit(id);
    }

    @PostMapping("/{id}/decision")
    public CreditApplication decide(
            @PathVariable Long id,
            @Valid @RequestBody CreditDecisionRequest request,
            Principal principal
    ) {
        return creditService.decide(id, request.approved(), request.comment(), principal.getName());
    }
}
