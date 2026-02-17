package com.sms.academic.repository;

import com.sms.academic.model.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    
    List<Exam> findBySchoolIdAndAcademicYearIdOrderByStartDateDesc(Long schoolId, Long academicYearId);
    
    List<Exam> findByAcademicYearIdAndIsActiveTrue(Long academicYearId);
    
    List<Exam> findBySchoolIdAndTermId(Long schoolId, Long termId);
    
    @Query("SELECT e FROM Exam e WHERE e.schoolId = :schoolId AND e.isPublished = true ORDER BY e.startDate DESC")
    List<Exam> findPublishedExams(@Param("schoolId") Long schoolId);
}