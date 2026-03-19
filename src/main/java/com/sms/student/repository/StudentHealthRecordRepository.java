package com.sms.student.repository;

import com.sms.student.entity.StudentHealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentHealthRecordRepository extends JpaRepository<StudentHealthRecord, Long> {
    
    Optional<StudentHealthRecord> findByStudentId(Long studentId);
    
    boolean existsByStudentId(Long studentId);
}