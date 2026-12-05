package com.gazavabank.admin.repository;

import com.gazavabank.admin.entity.UserSnapshot;
import com.gazavabank.admin.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserSnapshotRepository extends JpaRepository<UserSnapshot, Long> {

    List<UserSnapshot> findByStatus(UserStatus status);
}
