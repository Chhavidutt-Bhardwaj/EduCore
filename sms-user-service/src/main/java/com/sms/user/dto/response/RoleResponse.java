package com.sms.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Boolean isSystemRole;
    private Boolean isActive;
    private List<PermissionResponse> permissions;
    private LocalDateTime createdAt;
}