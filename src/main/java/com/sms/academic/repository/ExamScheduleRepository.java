package com.sms.academic.repository;

import com.sms.academic.model.ExamSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    
    List<ExamSchedule> findByExamIdOrderByExamDate(Long examId);
    
    List<ExamSchedule> findBySectionSubjectIdAndExamId(Long sectionSubjectId, Long examId);
    
    @Query("SELECT es FROM ExamSchedule es WHERE es.schoolId = :schoolId " +
           "AND es.examDate BETWEEN :startDate AND :endDate ORDER BY es.examDate")
    List<ExamSchedule> findByDateRange(@Param("schoolId") Long schoolId,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);
    
    List<ExamSchedule> findByInvigilatorId(Long invigilatorId);
}