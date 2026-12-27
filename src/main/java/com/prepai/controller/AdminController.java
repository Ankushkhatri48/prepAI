package com.prepai.controller;

import com.prepai.dto.ActivityLogDto;
import com.prepai.dto.AdminGlobalStatsDto;
import com.prepai.dto.AdminUserStatsDto;
import com.prepai.service.ActivityLogService;
import com.prepai.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ActivityLogService activityLogService;

    @GetMapping("/stats")
    public ResponseEntity<AdminGlobalStatsDto> getGlobalStats() {
        return ResponseEntity.ok(adminService.getGlobalStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserStatsDto>> getUsers() {
        return ResponseEntity.ok(adminService.getAllUserStats());
    }

    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<AdminUserStatsDto> toggleUser(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<AdminUserStatsDto> toggleRole(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(adminService.toggleUserRole(id, auth.getName()));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication auth) {
        adminService.deleteUser(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/logs")
    public ResponseEntity<List<ActivityLogDto>> getLogs() {
        return ResponseEntity.ok(activityLogService.getRecentLogs());
    }
}
