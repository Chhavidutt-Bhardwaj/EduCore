package com.sms.academic.repository;

import com.sms.academic.model.SectionSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionSubjectRepository extends JpaRepository<SectionSubject, Long> {
    
    List<SectionSubject> findBySectionIdAndIsActiveTrue(Long sectionId);
    
    List<SectionSubject> findByTeacherIdAndAcademicYearIdAndIsActiveTrue(Long teacherId, Long academicYearId);
    
    List<SectionSubject> findBySchoolIdAndAcademicYearId(Long schoolId, Long academicYearId);
    
    List<SectionSubject> findBySchoolIdAndTeacherIdAndIsActiveTrue(Long schoolId, Long teacherId);
    
    boolean existsBySectionIdAndSubjectIdAndAcademicYearId(Long sectionId, Long subjectId, Long academicYearId);
}