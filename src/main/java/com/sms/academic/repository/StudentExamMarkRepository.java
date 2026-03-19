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

    @Query("SELECT sem FROM StudentExamMark sem " +
           "WHERE sem.studentId = :studentId " +
           "AND sem.examScheduleId IN (SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId)")
    List<StudentExamMark> findByStudentIdAndExamId(
            @Param("studentId") Long studentId,
            @Param("examId") Long examId);

    @Query("SELECT sem FROM StudentExamMark sem " +
           "WHERE sem.examScheduleId IN (SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId)")
    List<StudentExamMark> findAllByExamId(@Param("examId") Long examId);

    // Count distinct students who have marks entered for an exam
    @Query("SELECT COUNT(DISTINCT sem.studentId) FROM StudentExamMark sem " +
           "WHERE sem.examScheduleId IN (SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId) " +
           "AND sem.marksObtained IS NOT NULL")
    long countStudentsWithMarksForExam(@Param("examId") Long examId);

    // Count marks entered for a specific schedule
    @Query("SELECT COUNT(sem) FROM StudentExamMark sem " +
           "WHERE sem.examScheduleId = :examScheduleId AND sem.marksObtained IS NOT NULL")
    long countMarksEntered(@Param("examScheduleId") Long examScheduleId);

    // Count total marks records for a schedule (entered + absent)
    long countByExamScheduleId(Long examScheduleId);

    // Get all marks for a specific exam schedule
    List<StudentExamMark> findByExamScheduleId(Long examScheduleId);

    // Student history ordered by exam date
    @Query("SELECT sem FROM StudentExamMark sem " +
           "JOIN ExamSchedule es ON sem.examScheduleId = es.id " +
           "JOIN Exam e ON es.examId = e.id " +
           "WHERE sem.studentId = :studentId " +
           "ORDER BY e.startDate DESC")
    List<StudentExamMark> findByStudentIdOrderByExamDateDesc(@Param("studentId") Long studentId);

    // All marks for an exam (for analytics - includes all schedules)
    @Query("SELECT sem FROM StudentExamMark sem " +
           "WHERE sem.examScheduleId IN " +
           "(SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId AND es.sectionSubjectId = :sectionSubjectId)")
    List<StudentExamMark> findByExamIdAndSectionSubjectId(
            @Param("examId") Long examId,
            @Param("sectionSubjectId") Long sectionSubjectId);

    // Check if student passed (marks >= passing marks)
    @Query("SELECT COUNT(sem) FROM StudentExamMark sem " +
           "JOIN ExamSchedule es ON sem.examScheduleId = es.id " +
           "WHERE sem.examScheduleId IN (SELECT e.id FROM ExamSchedule e WHERE e.examId = :examId) " +
           "AND sem.studentId = :studentId AND sem.marksObtained >= es.passingMarks")
    long countPassedSubjectsForStudent(
            @Param("studentId") Long studentId,
            @Param("examId") Long examId);

    // Total subjects in exam for student
    @Query("SELECT COUNT(sem) FROM StudentExamMark sem " +
           "WHERE sem.examScheduleId IN (SELECT es.id FROM ExamSchedule es WHERE es.examId = :examId) " +
           "AND sem.studentId = :studentId AND sem.isAbsent = false")
    long countAppearedSubjectsForStudent(
            @Param("studentId") Long studentId,
            @Param("examId") Long examId);
}