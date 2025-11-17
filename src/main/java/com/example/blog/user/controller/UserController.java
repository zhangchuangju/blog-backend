package com.example.blog.user.controller;

import com.example.blog.user.dto.UpdateUserRequest;
import com.example.blog.user.model.User;
import com.example.blog.user.service.UserPrincipal;
import com.example.blog.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(@Valid @RequestBody UpdateUserRequest request) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/me/stats")
    public ResponseEntity<UserStatsResponse> getMyStats() {
        Long userId = getCurrentUserId();
        long likes = userService.getUserReceivedLikes(userId);
        return ResponseEntity.ok(new UserStatsResponse(likes));
    }

    public record UserStatsResponse(long totalLikes) {}

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            throw new IllegalStateException("未登录");
        }
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getUser().getId();
    }
}

