package com.sms.student.repository;

import com.sms.student.entity.Student;
import com.sms.student.enums.Gender;
import com.sms.student.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // Basic lookups
    Optional<Student> findBySchoolIdAndAdmissionNumber(Long schoolId, String admissionNumber);
    
    Optional<Student> findBySchoolIdAndUserId(Long schoolId, Long userId);
    
    boolean existsBySchoolIdAndAdmissionNumber(Long schoolId, String admissionNumber);
    
    // Pageable queries
    Page<Student> findBySchoolIdAndStatus(Long schoolId, StudentStatus status, Pageable pageable);
    
    Page<Student> findBySchoolId(Long schoolId, Pageable pageable);
    
    // Search functionality
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId " +
           "AND (LOWER(s.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.admissionNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Student> searchStudents(@Param("schoolId") Long schoolId, 
                                  @Param("search") String search, 
                                  Pageable pageable);
    
    // Statistics methods
    long countBySchoolId(Long schoolId);
    
    long countBySchoolIdAndStatus(Long schoolId, StudentStatus status);
    
    long countBySchoolIdAndGender(Long schoolId, Gender gender);
    
    long countBySchoolIdAndAdmissionDateAfter(Long schoolId, LocalDate date);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolId = :schoolId " +
           "AND s.category = :category AND s.status = 'ACTIVE'")
    long countBySchoolIdAndCategory(@Param("schoolId") Long schoolId, 
                                     @Param("category") String category);
}