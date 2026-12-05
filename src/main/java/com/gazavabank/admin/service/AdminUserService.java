package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.UserSnapshot;
import com.gazavabank.admin.entity.UserStatus;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.exception.NotFoundException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.UserCommandEvent;
import com.gazavabank.admin.kafka.event.UserEvent;
import com.gazavabank.admin.repository.UserSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final String SERVICE_NAME = "UserService";

    private final UserSnapshotRepository userRepository;
    private final AdminEventProducer eventProducer;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<UserSnapshot> getUsers(UserStatus status) {
        return status != null ? userRepository.findByStatus(status) : userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public UserSnapshot getUser(Long userId) {
        return findUserOrThrow(userId);
    }

    @Transactional
    public UserSnapshot blockUser(Long userId, String reason, String adminUsername) {
        UserSnapshot user = findUserOrThrow(userId);
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ConflictException("User " + userId + " is already blocked");
        }

        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.BLOCKED);
        user.setBlockReason(reason);
        user.setUpdatedAt(now);

        UserSnapshot saved = userRepository.save(user);
        eventProducer.sendUserCommand(new UserCommandEvent(userId, "BLOCK", reason, adminUsername, now));
        auditService.log(adminUsername, SERVICE_NAME, "BLOCK_USER", String.valueOf(userId), reason);
        return saved;
    }

    @Transactional
    public UserSnapshot unblockUser(Long userId, String adminUsername) {
        UserSnapshot user = findUserOrThrow(userId);
        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new ConflictException("User " + userId + " is already active");
        }

        LocalDateTime now = LocalDateTime.now();
        user.setStatus(UserStatus.ACTIVE);
        user.setBlockReason(null);
        user.setUpdatedAt(now);

        UserSnapshot saved = userRepository.save(user);
        eventProducer.sendUserCommand(new UserCommandEvent(userId, "UNBLOCK", null, adminUsername, now));
        auditService.log(adminUsername, SERVICE_NAME, "UNBLOCK_USER", String.valueOf(userId), "Account unblocked");
        return saved;
    }

    @Transactional
    public void syncUser(UserEvent event) {
        UserSnapshot user = userRepository.findById(event.userId())
                .orElseGet(() -> UserSnapshot.builder()
                        .id(event.userId())
                        .status(UserStatus.ACTIVE)
                        .build());

        user.setEmail(event.email());
        user.setFullName(event.fullName());
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private UserSnapshot findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }
}
