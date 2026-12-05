package com.gazavabank.admin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_credit_applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditApplication {

    @Id
    private Long id;

    private Long userId;
    private BigDecimal amount;
    private Integer termMonths;
    private BigDecimal interestRate;

    @Enumerated(EnumType.STRING)
    private CreditStatus status;

    private String adminComment;
    private LocalDateTime createdAt;
    private LocalDateTime decidedAt;
}
