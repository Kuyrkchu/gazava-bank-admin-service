package com.gazavabank.admin.service;

import com.gazavabank.admin.entity.UserSnapshot;
import com.gazavabank.admin.entity.UserStatus;
import com.gazavabank.admin.exception.ConflictException;
import com.gazavabank.admin.kafka.AdminEventProducer;
import com.gazavabank.admin.kafka.event.UserCommandEvent;
import com.gazavabank.admin.repository.UserSnapshotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserSnapshotRepository userRepository;

    @Mock
    private AdminEventProducer eventProducer;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AdminUserService userService;

    @Test
    void blockActiveUserUpdatesStatusAndSendsCommand() {
        UserSnapshot user = UserSnapshot.builder()
                .id(15L)
                .email("ivan@gazavabank.ru")
                .fullName("Ivan Petrov")
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(15L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserSnapshot.class))).thenAnswer(inv -> inv.getArgument(0));

        UserSnapshot result = userService.blockUser(15L, "Suspicious activity", "admin");

        assertThat(result.getStatus()).isEqualTo(UserStatus.BLOCKED);
        assertThat(result.getBlockReason()).isEqualTo("Suspicious activity");

        ArgumentCaptor<UserCommandEvent> captor = ArgumentCaptor.forClass(UserCommandEvent.class);
        verify(eventProducer).sendUserCommand(captor.capture());
        assertThat(captor.getValue().action()).isEqualTo("BLOCK");
        assertThat(captor.getValue().reason()).isEqualTo("Suspicious activity");
        verify(auditService).log("admin", "UserService", "BLOCK_USER", "15", "Suspicious activity");
    }

    @Test
    void blockAlreadyBlockedUserThrowsConflict() {
        UserSnapshot user = UserSnapshot.builder()
                .id(16L)
                .status(UserStatus.BLOCKED)
                .build();

        when(userRepository.findById(16L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.blockUser(16L, "Duplicate block", "admin"))
                .isInstanceOf(ConflictException.class);

        verify(userRepository, never()).save(any());
        verify(eventProducer, never()).sendUserCommand(any());
    }

    @Test
    void unblockBlockedUserClearsReasonAndSendsCommand() {
        UserSnapshot user = UserSnapshot.builder()
                .id(17L)
                .status(UserStatus.BLOCKED)
                .blockReason("KYC expired")
                .build();

        when(userRepository.findById(17L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserSnapshot.class))).thenAnswer(inv -> inv.getArgument(0));

        UserSnapshot result = userService.unblockUser(17L, "admin");

        assertThat(result.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(result.getBlockReason()).isNull();

        ArgumentCaptor<UserCommandEvent> captor = ArgumentCaptor.forClass(UserCommandEvent.class);
        verify(eventProducer).sendUserCommand(captor.capture());
        assertThat(captor.getValue().action()).isEqualTo("UNBLOCK");
        verify(auditService).log("admin", "UserService", "UNBLOCK_USER", "17", "Account unblocked");
    }
}
