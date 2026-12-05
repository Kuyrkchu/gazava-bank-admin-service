package com.gazavabank.admin.controller;

import com.gazavabank.admin.dto.BlockUserRequest;
import com.gazavabank.admin.entity.UserSnapshot;
import com.gazavabank.admin.entity.UserStatus;
import com.gazavabank.admin.service.AdminUserService;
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
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService userService;

    @GetMapping
    public List<UserSnapshot> getUsers(@RequestParam(required = false) UserStatus status) {
        return userService.getUsers(status);
    }

    @GetMapping("/{id}")
    public UserSnapshot getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PostMapping("/{id}/block")
    public UserSnapshot blockUser(
            @PathVariable Long id,
            @Valid @RequestBody BlockUserRequest request,
            Principal principal
    ) {
        return userService.blockUser(id, request.reason(), principal.getName());
    }

    @PostMapping("/{id}/unblock")
    public UserSnapshot unblockUser(@PathVariable Long id, Principal principal) {
        return userService.unblockUser(id, principal.getName());
    }
}
