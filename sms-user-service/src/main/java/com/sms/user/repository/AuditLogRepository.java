package com.sms.user.repository;

import com.sms.user.entity.AuditLog;
import com.sms.user.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    Page<AuditLog> findBySchoolId(Long schoolId, Pageable pageable);
    
    Page<AuditLog> findByUserId(Long userId, Pageable pageable);
    
    Page<AuditLog> findBySchoolIdAndUserId(Long schoolId, Long userId, Pageable pageable);
    
    Page<AuditLog> findBySchoolIdAndAction(Long schoolId, AuditAction action, Pageable pageable);
    
    @Query("SELECT a FROM AuditLog a WHERE a.school.id = :schoolId AND a.entityType = :entityType AND a.entityId = :entityId")
    List<AuditLog> findByEntity(@Param("schoolId") Long schoolId, 
                                 @Param("entityType") String entityType, 
                                 @Param("entityId") Long entityId);
    
    @Query("SELECT a FROM AuditLog a WHERE a.school.id = :schoolId AND a.createdAt BETWEEN :startDate AND :endDate")
    Page<AuditLog> findByDateRange(@Param("schoolId") Long schoolId,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate,
                                    Pageable pageable);
}