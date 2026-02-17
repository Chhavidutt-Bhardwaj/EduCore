package com.sms.user.repository;

import com.sms.user.entity.Permission;
import com.sms.user.enums.PermissionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    Optional<Permission> findBySchoolIdAndPermissionName(Long schoolId, String permissionName);
    
    Optional<Permission> findBySchoolIdAndPermissionCode(Long schoolId, String permissionCode);
    
    List<Permission> findBySchoolIdAndIsActiveTrue(Long schoolId);
    
    List<Permission> findBySchoolIdAndModule(Long schoolId, PermissionModule module);
    
    List<Permission> findBySchoolId(Long schoolId);
    
    boolean existsBySchoolIdAndPermissionName(Long schoolId, String permissionName);
    
    boolean existsBySchoolIdAndPermissionCode(Long schoolId, String permissionCode);
}