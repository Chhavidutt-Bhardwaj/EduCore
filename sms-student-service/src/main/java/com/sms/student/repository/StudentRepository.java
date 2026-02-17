package com.sms.student.repository;

import com.sms.student.entity.*;
import com.sms.student.enums.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByAdmissionNumber(String admissionNumber);
    boolean existsByAdmissionNumber(String admissionNumber);
    List<Student> findBySchoolIdAndCurrentStatus(Long schoolId, StudentStatus status);
    
    @Query("SELECT s FROM Student s JOIN s.enrollments e WHERE e.section.id = :sectionId " +
           "AND e.academicYear.id = :academicYearId AND e.isActive = true")
    List<Student> findByCurrentEnrollment(@Param("sectionId") Long sectionId, 
                                          @Param("academicYearId") Long academicYearId);
}

