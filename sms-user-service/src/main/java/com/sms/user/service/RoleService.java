package com.sms.user.service;

import com.sms.common.response.ApiResponse;
import com.sms.user.dto.request.CreateRoleRequest;
import com.sms.user.dto.request.AssignRoleRequest;
import com.sms.user.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    ApiResponse<RoleResponse> createRole(CreateRoleRequest request);
    ApiResponse<RoleResponse> getRoleById(Long roleId);
    ApiResponse<List<RoleResponse>> getAllRoles();
    ApiResponse<RoleResponse> updateRole(Long roleId, CreateRoleRequest request);
    ApiResponse<Void> deleteRole(Long roleId);
    ApiResponse<Void> assignRoleToUser(AssignRoleRequest request);
    ApiResponse<Void> removeRoleFromUser(Long userId, Long roleId);
    ApiResponse<List<RoleResponse>> getUserRoles(Long userId);
}