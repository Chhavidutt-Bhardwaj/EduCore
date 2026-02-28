package com.sms.student.repository;

import com.sms.student.entity.StudentEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, Long> {
    
    Optional<StudentEnrollment> findByStudentIdAndIsCurrentTrue(Long studentId);
    
    List<StudentEnrollment> findByStudentIdOrderByAcademicYearIdDesc(Long studentId);
    
    List<StudentEnrollment> findBySectionIdAndIsCurrentTrue(Long sectionId);
    
    List<StudentEnrollment> findByAcademicYearIdAndGradeIdAndSectionId(Long academicYearId, Long gradeId, Long sectionId);
    
    boolean existsByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);
    
    @Modifying
    @Query("UPDATE StudentEnrollment se SET se.isCurrent = false WHERE se.studentId = :studentId")
    void unmarkCurrentEnrollment(@Param("studentId") Long studentId);
    
    long countBySectionIdAndIsCurrentTrue(Long sectionId);
}