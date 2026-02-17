package com.sms.academic.repository;

import com.sms.academic.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    
    List<Grade> findBySchoolIdAndIsActiveTrueOrderByGradeOrder(Long schoolId);
    
    List<Grade> findBySchoolIdOrderByGradeOrder(Long schoolId);
    
    Optional<Grade> findBySchoolIdAndGradeCode(Long schoolId, String gradeCode);
    
    boolean existsBySchoolIdAndGradeCode(Long schoolId, String gradeCode);
}