package com.sms.academic.repository;

import com.sms.academic.model.GradeSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeSubjectRepository extends JpaRepository<GradeSubject, Long> {
    
    List<GradeSubject> findByGradeIdAndAcademicYearId(Long gradeId, Long academicYearId);
    
    List<GradeSubject> findBySchoolIdAndAcademicYearId(Long schoolId, Long academicYearId);
    
    boolean existsBySchoolIdAndGradeIdAndSubjectIdAndAcademicYearId(
        Long schoolId, Long gradeId, Long subjectId, Long academicYearId);
}