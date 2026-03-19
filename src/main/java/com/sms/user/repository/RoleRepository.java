package com.sms.user.repository;

import com.sms.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    Optional<Role> findBySchoolIdAndRoleName(Long schoolId, String roleName);
    
    Optional<Role> findBySchoolIdAndRoleCode(Long schoolId, String roleCode);
    
    List<Role> findBySchoolIdAndIsActiveTrue(Long schoolId);
    
    List<Role> findBySchoolId(Long schoolId);
    
    boolean existsBySchoolIdAndRoleName(Long schoolId, String roleName);
    
    boolean existsBySchoolIdAndRoleCode(Long schoolId, String roleCode);
}