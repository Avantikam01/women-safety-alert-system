package com.womensafety.controller;

import com.womensafety.dto.UserProfileResponse;
import com.womensafety.security.AuthenticatedPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Returns the logged-in user's profile info for the dashboard.
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final com.womensafety.service.UserService userService;

    public UserController(com.womensafety.service.UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(@AuthenticationPrincipal AuthenticatedPrincipal principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getId()));
    }
}
