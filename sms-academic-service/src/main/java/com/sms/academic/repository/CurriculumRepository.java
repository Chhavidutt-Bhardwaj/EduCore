package com.sms.academic.repository;

import com.sms.academic.model.Curriculum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
    
    List<Curriculum> findByGradeSubjectIdAndAcademicYearIdOrderBySequenceOrder(
        Long gradeSubjectId, Long academicYearId);
    
    List<Curriculum> findByGradeSubjectIdAndAcademicYearIdAndTermIdOrderBySequenceOrder(
        Long gradeSubjectId, Long academicYearId, Long termId);
    
    @Query("SELECT COUNT(c) FROM Curriculum c WHERE c.gradeSubjectId = :gradeSubjectId " +
           "AND c.academicYearId = :academicYearId AND c.isCompleted = true")
    long countCompletedByGradeSubjectAndAcademicYear(@Param("gradeSubjectId") Long gradeSubjectId,
                                                      @Param("academicYearId") Long academicYearId);
}