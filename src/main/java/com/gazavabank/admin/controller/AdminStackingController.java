package com.gazavabank.admin.controller;

import com.gazavabank.admin.dto.StackingPlanRequest;
import com.gazavabank.admin.entity.StackingPlan;
import com.gazavabank.admin.service.AdminStackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/stacking/plans")
@RequiredArgsConstructor
public class AdminStackingController {

    private final AdminStackingService stackingService;

    @GetMapping
    public List<StackingPlan> getPlans() {
        return stackingService.getPlans();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StackingPlan createPlan(@Valid @RequestBody StackingPlanRequest request, Principal principal) {
        return stackingService.createPlan(request, principal.getName());
    }

    @PutMapping("/{id}")
    public StackingPlan updatePlan(
            @PathVariable Long id,
            @Valid @RequestBody StackingPlanRequest request,
            Principal principal
    ) {
        return stackingService.updatePlan(id, request, principal.getName());
    }

    @PatchMapping("/{id}/status")
    public StackingPlan togglePlan(
            @PathVariable Long id,
            @RequestParam boolean active,
            Principal principal
    ) {
        return stackingService.togglePlan(id, active, principal.getName());
    }
}
