package com.sms.student.repository;

import com.sms.student.entity.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuardianRepository extends JpaRepository<Guardian, Long> {
    
    List<Guardian> findByStudentIdOrderByIsPrimaryDesc(Long studentId);
    
    Optional<Guardian> findByStudentIdAndIsPrimaryTrue(Long studentId);
    
    List<Guardian> findBySchoolIdAndUserId(Long schoolId, Long userId);
    
    long countByStudentId(Long studentId);
}