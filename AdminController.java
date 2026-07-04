package com.womensafety.controller;

import com.womensafety.dto.AdminLoginRequest;
import com.womensafety.dto.ApiResponse;
import com.womensafety.dto.AuthResponse;
import com.womensafety.model.User;
import com.womensafety.service.AdminService;
import com.womensafety.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only endpoints protected by ROLE_ADMIN (see SecurityConfig).
 * Allows the admin to log in, view/search all registered users,
 * view all SOS alerts across the platform, and remove records.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AlertService alertService;

    public AdminController(AdminService adminService, AlertService alertService) {
        this.adminService = adminService;
        this.alertService = alertService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return ResponseEntity.ok(adminService.login(request));
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(adminService.searchUsers(search));
        }
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.of(true, "User deleted successfully"));
    }

    @GetMapping("/alerts")
    public ResponseEntity<?> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @DeleteMapping("/alerts/{alertId}")
    public ResponseEntity<ApiResponse> deleteAlert(@PathVariable Long alertId) {
        alertService.deleteAlert(alertId);
        return ResponseEntity.ok(ApiResponse.of(true, "Alert deleted successfully"));
    }
}
