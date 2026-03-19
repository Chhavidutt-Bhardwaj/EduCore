package com.sms.academic.repository;

import com.sms.academic.model.Subject;
import com.sms.academic.enums.SubjectType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    
    List<Subject> findBySchoolIdAndIsActiveTrueOrderBySubjectName(Long schoolId);
    
    List<Subject> findBySchoolIdAndSubjectType(Long schoolId, SubjectType subjectType);
    
    Optional<Subject> findBySchoolIdAndSubjectCode(Long schoolId, String subjectCode);
    
    boolean existsBySchoolIdAndSubjectCode(Long schoolId, String subjectCode);
}