package com.gazavabank.admin.repository;

import com.gazavabank.admin.entity.StackingPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StackingPlanRepository extends JpaRepository<StackingPlan, Long> {

    boolean existsByName(String name);

    Optional<StackingPlan> findByName(String name);
}
