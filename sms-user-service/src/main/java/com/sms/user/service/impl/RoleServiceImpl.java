package com.sms.user.service.impl;

import com.sms.common.exception.*;
import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.AssignRoleRequest;
import com.sms.user.dto.request.CreateRoleRequest;
import com.sms.user.dto.response.PermissionResponse;
import com.sms.user.dto.response.RoleResponse;
import com.sms.user.entity.Permission;
import com.sms.user.entity.Role;
import com.sms.user.entity.School;
import com.sms.user.entity.User;
import com.sms.user.repository.PermissionRepository;
import com.sms.user.repository.RoleRepository;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.repository.UserRepository;
import com.sms.user.security.TenantContext;
import com.sms.user.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements RoleService {
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    
    @Override
    public ApiResponse<RoleResponse> createRole(CreateRoleRequest request) {
        log.info("==> Creating role: {}", request.getRoleName());
        
        Long schoolId = TenantContext.getTenantId();
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("School", schoolId.toString()));
        
        // Check if role already exists
        if (roleRepository.existsBySchoolIdAndRoleName(schoolId, request.getRoleName())) {
            log.warn("Role already exists: {}", request.getRoleName());
            throw new DuplicateResourceException("Role", "role name", request.getRoleName());
        }
        
        if (roleRepository.existsBySchoolIdAndRoleCode(schoolId, request.getRoleCode())) {
            log.warn("Role code already exists: {}", request.getRoleCode());
            throw new DuplicateResourceException("Role", "role code", request.getRoleCode());
        }
        
        // Create role
        Role role = Role.builder()
            .school(school)
            .roleName(request.getRoleName())
            .roleCode(request.getRoleCode())
            .description(request.getDescription())
            .isSystemRole(false)
            .isActive(true)
            .permissions(new ArrayList<>())
            .build();
        
        // Add permissions if provided
        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
            List<Permission> permissions = permissionRepository.findAllById(request.getPermissionIds());
            role.setPermissions(permissions);
        }
        
        role = roleRepository.save(role);
        
        log.info("<== Role created successfully: {} (ID: {})", role.getRoleName(), role.getId());
        
        return ApiResponse.success("Role created successfully", mapToRoleResponse(role));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<RoleResponse> getRoleById(Long roleId) {
        log.info("==> Fetching role by ID: {}", roleId);
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new ResourceNotFoundException("Role", roleId.toString()));
        
        log.info("<== Role retrieved: {}", role.getRoleName());
        
        return ApiResponse.success("Role retrieved successfully", mapToRoleResponse(role));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<RoleResponse>> getAllRoles() {
        log.info("==> Fetching all roles");
        
        Long schoolId = TenantContext.getTenantId();
        List<Role> roles = roleRepository.findBySchoolIdAndIsActiveTrue(schoolId);
        
        log.debug("Found {} roles", roles.size());
        
        List<RoleResponse> responses = roles.stream()
            .map(this::mapToRoleResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} roles", responses.size());
        
        return ApiResponse.success("Roles retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<RoleResponse> updateRole(Long roleId, CreateRoleRequest request) {
        log.info("==> Updating role: {}", roleId);
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new ResourceNotFoundException("Role", roleId.toString()));
        
        if (role.getIsSystemRole()) {
            log.warn("Cannot update system role: {}", role.getRoleName());
            throw new InvalidRequestException("Cannot update system role");
        }
        
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        
        // Update permissions
        if (request.getPermissionIds() != null) {
            List<Permission> permissions = permissionRepository.findAllById(request.getPermissionIds());
            role.setPermissions(permissions);
        }
        
        role = roleRepository.save(role);
        
        log.info("<== Role updated successfully: {}", role.getRoleName());
        
        return ApiResponse.success("Role updated successfully", mapToRoleResponse(role));
    }
    
    @Override
    public ApiResponse<Void> deleteRole(Long roleId) {
        log.info("==> Deleting role: {}", roleId);
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new ResourceNotFoundException("Role", roleId.toString()));
        
        if (role.getIsSystemRole()) {
            log.warn("Cannot delete system role: {}", role.getRoleName());
            throw new InvalidRequestException("Cannot delete system role");
        }
        
        // Soft delete
        role.setIsActive(false);
        roleRepository.save(role);
        
        log.info("<== Role deleted: {}", role.getRoleName());
        
        return ApiResponse.success("Role deleted successfully");
    }
    
    @Override
    public ApiResponse<Void> assignRoleToUser(AssignRoleRequest request) {
        log.info("==> Assigning roles to user: {}", request.getUserId());
        
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId().toString()));
        
        List<Role> roles = roleRepository.findAllById(request.getRoleIds());
        
        if (roles.size() != request.getRoleIds().size()) {
            throw new InvalidRequestException("One or more role IDs are invalid");
        }
        
        user.setRoles(roles);
        userRepository.save(user);
        
        log.info("<== Roles assigned successfully to user: {}", user.getEmail());
        
        return ApiResponse.success("Roles assigned successfully");
    }
    
    @Override
    public ApiResponse<Void> removeRoleFromUser(Long userId, Long roleId) {
        log.info("==> Removing role {} from user: {}", roleId, userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        
        user.getRoles().removeIf(role -> role.getId().equals(roleId));
        userRepository.save(user);
        
        log.info("<== Role removed successfully from user: {}", user.getEmail());
        
        return ApiResponse.success("Role removed successfully");
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<RoleResponse>> getUserRoles(Long userId) {
        log.info("==> Fetching roles for user: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        
        List<RoleResponse> responses = user.getRoles().stream()
            .map(this::mapToRoleResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} roles for user", responses.size());
        
        return ApiResponse.success("User roles retrieved successfully", responses);
    }
    
    private RoleResponse mapToRoleResponse(Role role) {
        List<PermissionResponse> permissions = role.getPermissions().stream()
            .map(this::mapToPermissionResponse)
            .collect(Collectors.toList());
        
        return RoleResponse.builder()
            .id(role.getId())
            .roleName(role.getRoleName())
            .roleCode(role.getRoleCode())
            .description(role.getDescription())
            .isSystemRole(role.getIsSystemRole())
            .isActive(role.getIsActive())
            .permissions(permissions)
            .createdAt(role.getCreatedAt())
            .build();
    }
    
    private PermissionResponse mapToPermissionResponse(Permission permission) {
        return PermissionResponse.builder()
            .id(permission.getId())
            .permissionName(permission.getPermissionName())
            .permissionCode(permission.getPermissionCode())
            .module(permission.getModule().name())
            .action(permission.getAction().name())
            .description(permission.getDescription())
            .isActive(permission.getIsActive())
            .build();
    }
}