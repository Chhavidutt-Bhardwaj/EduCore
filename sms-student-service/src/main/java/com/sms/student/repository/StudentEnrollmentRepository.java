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
    List<StudentEnrollment> findByStudentId(Long studentId);

    Optional<StudentEnrollment> findByStudentIdAndIsActiveTrue(Long studentId);

    boolean existsByStudentIdAndAcademicYearIdAndIsActiveTrue(Long studentId, Long academicYearId);

    List<StudentEnrollment> findBySectionIdAndAcademicYearIdAndIsActiveTrue(Long sectionId, Long academicYearId);

    @Modifying
    @Query("UPDATE StudentEnrollment e SET e.isActive = false WHERE e.student.id = :studentId")
    void deactivatePreviousEnrollments(@Param("studentId") Long studentId);
}
