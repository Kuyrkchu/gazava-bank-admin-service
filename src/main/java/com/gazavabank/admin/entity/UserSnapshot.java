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

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSnapshot {

    @Id
    private Long id;

    private String email;
    private String fullName;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    private String blockReason;
    private LocalDateTime updatedAt;
}
