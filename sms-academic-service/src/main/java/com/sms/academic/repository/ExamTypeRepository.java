package com.sms.academic.repository;

import com.sms.academic.model.ExamType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamTypeRepository extends JpaRepository<ExamType, Long> {
    
    List<ExamType> findBySchoolIdAndIsActiveTrueOrderByExamTypeName(Long schoolId);
    
    Optional<ExamType> findBySchoolIdAndExamCode(Long schoolId, String examCode);
    
    boolean existsBySchoolIdAndExamCode(Long schoolId, String examCode);
}