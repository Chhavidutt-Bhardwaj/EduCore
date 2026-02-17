package com.sms.user.controller;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.AssignRoleRequest;
import com.sms.user.dto.request.CreateRoleRequest;
import com.sms.user.dto.response.RoleResponse;
import com.sms.user.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
    
    private final RoleService roleService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody CreateRoleRequest request) {
        log.info("POST /api/roles - Role: {}", request.getRoleName());
        ApiResponse<RoleResponse> response = roleService.createRole(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{roleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleById(@PathVariable Long roleId) {
        log.info("GET /api/roles/{}", roleId);
        ApiResponse<RoleResponse> response = roleService.getRoleById(roleId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        log.info("GET /api/roles");
        ApiResponse<List<RoleResponse>> response = roleService.getAllRoles();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{roleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @PathVariable Long roleId,
            @Valid @RequestBody CreateRoleRequest request) {
        log.info("PUT /api/roles/{}", roleId);
        ApiResponse<RoleResponse> response = roleService.updateRole(roleId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable Long roleId) {
        log.info("DELETE /api/roles/{}", roleId);
        ApiResponse<Void> response = roleService.deleteRole(roleId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> assignRoleToUser(@Valid @RequestBody AssignRoleRequest request) {
        log.info("POST /api/roles/assign - User: {}", request.getUserId());
        ApiResponse<Void> response = roleService.assignRoleToUser(request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/users/{userId}/roles/{roleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeRoleFromUser(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        log.info("DELETE /api/roles/users/{}/roles/{}", userId, roleId);
        ApiResponse<Void> response = roleService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getUserRoles(@PathVariable Long userId) {
        log.info("GET /api/roles/users/{}", userId);
        ApiResponse<List<RoleResponse>> response = roleService.getUserRoles(userId);
        return ResponseEntity.ok(response);
    }
}