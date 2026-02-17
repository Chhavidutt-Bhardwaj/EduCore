package com.sms.academic.repository;

import com.sms.academic.model.StudentExamMark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentExamMarkRepository extends JpaRepository<StudentExamMark, Long> {
    
    List<StudentExamMark> findByExamScheduleIdOrderByStudentId(Long examScheduleId);
    
    List<StudentExamMark> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    
    Optional<StudentExamMark> findByExamScheduleIdAndStudentId(Long examScheduleId, Long studentId);
    
    @Query("SELECT sem FROM StudentExamMark sem WHERE sem.studentId = :studentId " +
           "AND sem.examScheduleId IN (SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId)")
    List<StudentExamMark> findByStudentIdAndExamId(@Param("studentId") Long studentId, 
                                                     @Param("examId") Long examId);
    
    @Query("SELECT COUNT(sem) FROM StudentExamMark sem WHERE sem.examScheduleId = :examScheduleId " +
           "AND sem.marksObtained IS NOT NULL")
    long countMarksEntered(@Param("examScheduleId") Long examScheduleId);
}