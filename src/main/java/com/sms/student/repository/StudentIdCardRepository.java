package com.sms.student.repository;

import com.sms.student.entity.StudentIdCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentIdCardRepository extends JpaRepository<StudentIdCard, Long> {
    Optional<StudentIdCard> findByStudentIdAndAcademicYearId(Long studentId, Long academicYearId);

    Optional<StudentIdCard> findByCardNumber(String cardNumber);
}
