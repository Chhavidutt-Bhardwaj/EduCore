package com.sms.academic.impl;

import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.response.*;
import com.sms.academic.entity.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.StudentAcademicHistoryService;
import com.sms.student.entity.Student;
import com.sms.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentAcademicHistoryServiceImpl implements StudentAcademicHistoryService {
    
    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final StudentExamMarkRepository examMarkRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final ExamRepository examRepository;
    private final AcademicYearRepository academicYearRepository;
    
    @Override
    public ApiResponse<StudentAcademicProfileResponse> getStudentAcademicProfile(Long studentId) {
        log.info("==> Generating academic profile for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        // Get current enrollment
        StudentEnrollment currentEnrollment = enrollmentRepository
            .findByStudentIdAndIsActiveTrue(studentId)
            .orElse(null);
        
        // Get all academic years
        List<AcademicYearSummaryResponse> academicHistory = getAcademicYearSummaries(studentId);
        
        // Calculate overall statistics
        Map<String, Object> overallStats = calculateOverallStatistics(studentId);
        
        StudentAcademicProfileResponse profile = StudentAcademicProfileResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .admissionNumber(student.getAdmissionNumber())
            .currentGrade(currentEnrollment != null ? 
                currentEnrollment.getSection().getGrade().getGradeName() : null)
            .currentSection(currentEnrollment != null ? 
                currentEnrollment.getSection().getSectionName() : null)
            .currentAcademicYear(currentEnrollment != null ? 
                currentEnrollment.getAcademicYear().getYearName() : null)
            .overallGPA(new BigDecimal(overallStats.get("overallGPA").toString()))
            .overallAttendancePercentage(new BigDecimal(overallStats.get("attendancePercentage").toString()))
            .totalExamsAppeared((Integer) overallStats.get("totalExams"))
            .totalAssignmentsSubmitted((Integer) overallStats.get("totalAssignments"))
            .academicYearSummaries(academicHistory)
            .strengths((List<String>) overallStats.get("strengths"))
            .areasOfImprovement((List<String>) overallStats.get("weaknesses"))
            .build();
        
        log.info("<== Academic profile generated successfully for student: {}", studentId);
        
        return ApiResponse.success("Student academic profile retrieved successfully", profile);
    }
    
    @Override
    public ApiResponse<List<AcademicYearSummaryResponse>> getStudentAcademicHistory(Long studentId) {
        log.info("==> Fetching academic history for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        List<AcademicYearSummaryResponse> history = getAcademicYearSummaries(studentId);
        
        log.info("<== Academic history retrieved: {} years", history.size());
        
        return ApiResponse.success("Academic history retrieved successfully", history);
    }
    
    @Override
    public ApiResponse<TermWisePerformanceResponse> getTermWisePerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching term-wise performance for student: {}, year: {}", studentId, academicYearId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));
        
        // Get exams by term
        List<Exam> exams = examRepository.findByAcademicYearId(academicYearId);
        
        Map<String, TermPerformance> termPerformanceMap = new HashMap<>();
        
        for (Exam exam : exams) {
            String termName = exam.getTerm() != null ? exam.getTerm().getTermName() : "General";
            
            TermPerformance termPerf = termPerformanceMap.computeIfAbsent(termName, k -> TermPerformance.builder()
                .termName(termName)
                .exams(new ArrayList<>())
                .build());
            
            // Get student marks for this exam
            List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamScheduleExamId(studentId, exam.getId());
            
            if (!marks.isEmpty()) {
                BigDecimal totalMarks = marks.stream()
                    .map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal obtainedMarks = marks.stream()
                    .filter(m -> m.getMarksObtained() != null)
                    .map(StudentExamMark::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                double percentage = totalMarks.compareTo(BigDecimal.ZERO) > 0 ?
                    obtainedMarks.divide(totalMarks, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0;
                
                ExamPerformanceSummary examSummary = ExamPerformanceSummary.builder()
                    .examId(exam.getId())
                    .examName(exam.getExamName())
                    .totalMarks(totalMarks)
                    .marksObtained(obtainedMarks)
                    .percentage(percentage)
                    .grade(calculateGrade(percentage))
                    .rank(calculateRank(studentId, exam.getId()))
                    .build();
                
                termPerf.getExams().add(examSummary);
            }
        }
        
        // Calculate term averages
        List<TermPerformance> termPerformances = termPerformanceMap.values().stream()
            .peek(tp -> {
                if (!tp.getExams().isEmpty()) {
                    double avgPercentage = tp.getExams().stream()
                        .mapToDouble(ExamPerformanceSummary::getPercentage)
                        .average()
                        .orElse(0.0);
                    tp.setAveragePercentage(avgPercentage);
                    tp.setOverallGrade(calculateGrade(avgPercentage));
                }
            })
            .collect(Collectors.toList());
        
        TermWisePerformanceResponse response = TermWisePerformanceResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .academicYear(academicYear.getYearName())
            .termPerformances(termPerformances)
            .build();
        
        log.info("<== Term-wise performance retrieved: {} terms", termPerformances.size());
        
        return ApiResponse.success("Term-wise performance retrieved successfully", response);
    }
    
    @Override
    public ApiResponse<SubjectWisePerformanceResponse> getSubjectWisePerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching subject-wise performance for student: {}, year: {}", studentId, academicYearId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));
        
        // Get all marks for this student in this academic year
        List<StudentExamMark> allMarks = examMarkRepository.findByStudentIdAndAcademicYearId(studentId, academicYearId);
        
        // Group by subject
        Map<String, List<StudentExamMark>> subjectMarksMap = allMarks.stream()
            .collect(Collectors.groupingBy(mark -> 
                mark.getExamSchedule().getSectionSubject().getSubject().getSubjectName()));
        
        List<SubjectPerformance> subjectPerformances = subjectMarksMap.entrySet().stream()
            .map(entry -> {
                String subjectName = entry.getKey();
                List<StudentExamMark> marks = entry.getValue();
                
                BigDecimal totalMarks = marks.stream()
                    .map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal obtainedMarks = marks.stream()
                    .filter(m -> m.getMarksObtained() != null)
                    .map(StudentExamMark::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                double percentage = totalMarks.compareTo(BigDecimal.ZERO) > 0 ?
                    obtainedMarks.divide(totalMarks, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0;
                
                // Calculate trend (comparing with previous exams)
                String trend = calculateSubjectTrend(marks);
                
                return SubjectPerformance.builder()
                    .subjectName(subjectName)
                    .totalExams(marks.size())
                    .averagePercentage(percentage)
                    .highestMarks(marks.stream()
                        .filter(m -> m.getMarksObtained() != null)
                        .map(m -> m.getMarksObtained()
                            .divide(m.getTotalMarks(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue())
                        .max(Double::compare)
                        .orElse(0.0))
                    .lowestMarks(marks.stream()
                        .filter(m -> m.getMarksObtained() != null)
                        .map(m -> m.getMarksObtained()
                            .divide(m.getTotalMarks(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue())
                        .min(Double::compare)
                        .orElse(0.0))
                    .grade(calculateGrade(percentage))
                    .trend(trend)
                    .build();
            })
            .sorted(Comparator.comparing(SubjectPerformance::getAveragePercentage).reversed())
            .collect(Collectors.toList());
        
        // Identify best and worst subjects
        String bestSubject = subjectPerformances.stream()
            .findFirst()
            .map(SubjectPerformance::getSubjectName)
            .orElse(null);
        
        String worstSubject = subjectPerformances.stream()
            .reduce((first, second) -> second)
            .map(SubjectPerformance::getSubjectName)
            .orElse(null);
        
        SubjectWisePerformanceResponse response = SubjectWisePerformanceResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .academicYear(academicYear.getYearName())
            .subjectPerformances(subjectPerformances)
            .bestSubject(bestSubject)
            .worstSubject(worstSubject)
            .build();
        
        log.info("<== Subject-wise performance retrieved: {} subjects", subjectPerformances.size());
        
        return ApiResponse.success("Subject-wise performance retrieved successfully", response);
    }
    
    @Override
    public ApiResponse<AttendanceSummaryResponse> getAttendanceSummary(Long studentId, Long academicYearId) {
        log.info("==> Fetching attendance summary for student: {}, year: {}", studentId, academicYearId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));
        
        // Get attendance records
        List<StudentAttendance> attendanceRecords = attendanceRepository.findByStudentIdAndDateBetween(
            studentId, academicYear.getStartDate(), academicYear.getEndDate());
        
        long totalDays = attendanceRecords.size();
        long presentDays = attendanceRecords.stream()
            .filter(a -> a.getAttendanceStatus() == AttendanceStatus.PRESENT)
            .count();
        long absentDays = attendanceRecords.stream()
            .filter(a -> a.getAttendanceStatus() == AttendanceStatus.ABSENT)
            .count();
        long leaveDays = attendanceRecords.stream()
            .filter(a -> a.getAttendanceStatus() == AttendanceStatus.ON_LEAVE)
            .count();
        long lateDays = attendanceRecords.stream()
            .filter(a -> a.getAttendanceStatus() == AttendanceStatus.LATE)
            .count();
        
        double attendancePercentage = totalDays > 0 ? 
            (double) presentDays / totalDays * 100 : 0.0;
        
        // Monthly breakdown
        Map<String, MonthlyAttendance> monthlyMap = attendanceRecords.stream()
            .collect(Collectors.groupingBy(a -> 
                a.getAttendanceDate().getYear() + "-" + 
                String.format("%02d", a.getAttendanceDate().getMonthValue())))
            .entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> {
                    List<StudentAttendance> monthRecords = e.getValue();
                    long monthTotal = monthRecords.size();
                    long monthPresent = monthRecords.stream()
                        .filter(a -> a.getAttendanceStatus() == AttendanceStatus.PRESENT)
                        .count();
                    
                    return MonthlyAttendance.builder()
                        .month(e.getKey())
                        .totalDays((int) monthTotal)
                        .presentDays((int) monthPresent)
                        .percentage(monthTotal > 0 ? (double) monthPresent / monthTotal * 100 : 0.0)
                        .build();
                }
            ));
        
        AttendanceSummaryResponse response = AttendanceSummaryResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .academicYear(academicYear.getYearName())
            .totalDays((int) totalDays)
            .presentDays((int) presentDays)
            .absentDays((int) absentDays)
            .leaveDays((int) leaveDays)
            .lateDays((int) lateDays)
            .attendancePercentage(attendancePercentage)
            .monthlyAttendance(new ArrayList<>(monthlyMap.values()))
            .build();
        
        log.info("<== Attendance summary retrieved: {}% attendance", attendancePercentage);
        
        return ApiResponse.success("Attendance summary retrieved successfully", response);
    }
    
    @Override
    public ApiResponse<List<ExamPerformanceResponse>> getExamPerformanceHistory(Long studentId) {
        log.info("==> Fetching exam performance history for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        // Get all exams the student has appeared in
        List<StudentExamMark> allMarks = examMarkRepository.findByStudentIdOrderByExamScheduleExamStartDateDesc(studentId);
        
        // Group by exam
        Map<Long, List<StudentExamMark>> examMarksMap = allMarks.stream()
            .collect(Collectors.groupingBy(mark -> mark.getExamSchedule().getExam().getId()));
        
        List<ExamPerformanceResponse> performances = examMarksMap.entrySet().stream()
            .map(entry -> {
                Exam exam = examRepository.findById(entry.getKey()).orElse(null);
                if (exam == null) return null;
                
                List<StudentExamMark> marks = entry.getValue();
                
                BigDecimal totalMarks = marks.stream()
                    .map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal obtainedMarks = marks.stream()
                    .filter(m -> m.getMarksObtained() != null)
                    .map(StudentExamMark::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                double percentage = totalMarks.compareTo(BigDecimal.ZERO) > 0 ?
                    obtainedMarks.divide(totalMarks, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0;
                
                // Subject-wise breakdown
                List<SubjectMark> subjectMarks = marks.stream()
                    .map(mark -> SubjectMark.builder()
                        .subjectName(mark.getExamSchedule().getSectionSubject().getSubject().getSubjectName())
                        .totalMarks(mark.getTotalMarks())
                        .marksObtained(mark.getMarksObtained())
                        .percentage(mark.getMarksObtained() != null && mark.getTotalMarks().compareTo(BigDecimal.ZERO) > 0 ?
                            mark.getMarksObtained().divide(mark.getTotalMarks(), 4, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0)
                        .grade(mark.getGradeLetter())
                        .build())
                    .collect(Collectors.toList());
                
                return ExamPerformanceResponse.builder()
                    .examId(exam.getId())
                    .examName(exam.getExamName())
                    .examType(exam.getExamType().getExamTypeName())
                    .academicYear(exam.getAcademicYear().getYearName())
                    .termName(exam.getTerm() != null ? exam.getTerm().getTermName() : null)
                    .examDate(exam.getStartDate())
                    .totalMarks(totalMarks)
                    .marksObtained(obtainedMarks)
                    .percentage(percentage)
                    .overallGrade(calculateGrade(percentage))
                    .rank(calculateRank(studentId, exam.getId()))
                    .totalStudents(getTotalStudentsInExam(exam.getId()))
                    .subjectMarks(subjectMarks)
                    .build();
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        log.info("<== Exam performance history retrieved: {} exams", performances.size());
        
        return ApiResponse.success("Exam performance history retrieved successfully", performances);
    }
    
    @Override
    public ApiResponse<List<AssignmentPerformanceResponse>> getAssignmentPerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching assignment performance for student: {}, year: {}", studentId, academicYearId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        // Get submissions for this academic year
        List<AssignmentSubmission> submissions = submissionRepository.findByStudentIdAndAcademicYearId(studentId, academicYearId);
        
        // Group by subject
        Map<String, List<AssignmentSubmission>> subjectSubmissionsMap = submissions.stream()
            .collect(Collectors.groupingBy(sub -> 
                sub.getAssignment().getSectionSubject().getSubject().getSubjectName()));
        
        List<AssignmentPerformanceResponse> performances = subjectSubmissionsMap.entrySet().stream()
            .map(entry -> {
                String subjectName = entry.getKey();
                List<AssignmentSubmission> subs = entry.getValue();
                
                int totalAssignments = subs.size();
                long submittedCount = subs.stream()
                    .filter(s -> s.getStatus() != SubmissionStatus.PENDING)
                    .count();
                long gradedCount = subs.stream()
                    .filter(s -> s.getStatus() == SubmissionStatus.GRADED)
                    .count();
                long lateCount = subs.stream()
                    .filter(s -> s.getStatus() == SubmissionStatus.LATE)
                    .count();
                
                double averageScore = subs.stream()
                    .filter(s -> s.getMarksObtained() != null && s.getAssignment().getMaxMarks() != null)
                    .mapToDouble(s -> s.getMarksObtained()
                        .divide(s.getAssignment().getMaxMarks(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue())
                    .average()
                    .orElse(0.0);
                
                return AssignmentPerformanceResponse.builder()
                    .subjectName(subjectName)
                    .totalAssignments(totalAssignments)
                    .submittedAssignments((int) submittedCount)
                    .gradedAssignments((int) gradedCount)
                    .lateSubmissions((int) lateCount)
                    .averageScore(averageScore)
                    .submissionRate(totalAssignments > 0 ? (double) submittedCount / totalAssignments * 100 : 0.0)
                    .build();
            })
            .collect(Collectors.toList());
        
        log.info("<== Assignment performance retrieved: {} subjects", performances.size());
        
        return ApiResponse.success("Assignment performance retrieved successfully", performances);
    }
    
    @Override
    public ApiResponse<StudentRankingResponse> getStudentRanking(Long studentId, Long examId) {
        log.info("==> Calculating student ranking for student: {}, exam: {}", studentId, examId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));
        
        // Get all students' marks for this exam
        List<StudentExamMark> allMarks = examMarkRepository.findByExamScheduleExamId(examId);
        
        // Calculate total marks for each student
        Map<Long, BigDecimal> studentTotals = allMarks.stream()
            .collect(Collectors.groupingBy(
                mark -> mark.getStudent().getId(),
                Collectors.reducing(
                    BigDecimal.ZERO,
                    mark -> mark.getMarksObtained() != null ? mark.getMarksObtained() : BigDecimal.ZERO,
                    BigDecimal::add
                )
            ));
        
        // Sort by marks descending
        List<Map.Entry<Long, BigDecimal>> sortedStudents = studentTotals.entrySet().stream()
            .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
            .collect(Collectors.toList());
        
        // Find student's rank
        int rank = 0;
        BigDecimal studentTotal = studentTotals.getOrDefault(studentId, BigDecimal.ZERO);
        
        for (int i = 0; i < sortedStudents.size(); i++) {
            if (sortedStudents.get(i).getKey().equals(studentId)) {
                rank = i + 1;
                break;
            }
        }
        
        // Get top 3 students
        List<StudentRankInfo> topStudents = sortedStudents.stream()
            .limit(3)
            .map(entry -> {
                Student s = studentRepository.findById(entry.getKey()).orElse(null);
                return s != null ? StudentRankInfo.builder()
                    .studentId(s.getId())
                    .studentName(s.getUser().getFirstName() + " " + s.getUser().getLastName())
                    .admissionNumber(s.getAdmissionNumber())
                    .totalMarks(entry.getValue())
                    .build() : null;
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        StudentRankingResponse response = StudentRankingResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .examId(examId)
            .examName(exam.getExamName())
            .rank(rank)
            .totalStudents(sortedStudents.size())
            .totalMarks(studentTotal)
            .topStudents(topStudents)
            .percentile(sortedStudents.size() > 0 ? 
                (double) (sortedStudents.size() - rank + 1) / sortedStudents.size() * 100 : 0.0)
            .build();
        
        log.info("<== Student ranking calculated: Rank {}/{}", rank, sortedStudents.size());
        
        return ApiResponse.success("Student ranking retrieved successfully", response);
    }
    
    @Override
    public ApiResponse<StudentProgressReportResponse> generateProgressReport(Long studentId, Long academicYearId) {
        log.info("==> Generating progress report for student: {}, year: {}", studentId, academicYearId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));
        
        // Get various performance metrics
        ApiResponse<TermWisePerformanceResponse> termPerf = getTermWisePerformance(studentId, academicYearId);
        ApiResponse<SubjectWisePerformanceResponse> subjectPerf = getSubjectWisePerformance(studentId, academicYearId);
        ApiResponse<AttendanceSummaryResponse> attendanceSum = getAttendanceSummary(studentId, academicYearId);
        ApiResponse<List<AssignmentPerformanceResponse>> assignmentPerf = getAssignmentPerformance(studentId, academicYearId);
        
        // Generate recommendations
        List<String> recommendations = generateRecommendations(
            subjectPerf.getData(), 
            attendanceSum.getData(),
            assignmentPerf.getData()
        );
        
        StudentProgressReportResponse report = StudentProgressReportResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .admissionNumber(student.getAdmissionNumber())
            .academicYear(academicYear.getYearName())
            .termWisePerformance(termPerf.getData())
            .subjectWisePerformance(subjectPerf.getData())
            .attendanceSummary(attendanceSum.getData())
            .assignmentPerformance(assignmentPerf.getData())
            .recommendations(recommendations)
            .generatedDate(LocalDate.now())
            .build();
        
        log.info("<== Progress report generated successfully");
        
        return ApiResponse.success("Progress report generated successfully", report);
    }
    
    @Override
    public ApiResponse<StudentTranscriptResponse> generateTranscript(Long studentId) {
        log.info("==> Generating transcript for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        // Get all academic years
        List<AcademicYearSummaryResponse> academicHistory = getAcademicYearSummaries(studentId);
        
        // Calculate cumulative statistics
        double cumulativeGPA = academicHistory.stream()
            .mapToDouble(AcademicYearSummaryResponse::getOverallGPA)
            .average()
            .orElse(0.0);
        
        double cumulativeAttendance = academicHistory.stream()
            .mapToDouble(AcademicYearSummaryResponse::getAttendancePercentage)
            .average()
            .orElse(0.0);
        
        StudentTranscriptResponse transcript = StudentTranscriptResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .admissionNumber(student.getAdmissionNumber())
            .dateOfBirth(student.getDateOfBirth())
            .admissionDate(student.getAdmissionDate())
            .currentStatus(student.getCurrentStatus().toString())
            .academicHistory(academicHistory)
            .cumulativeGPA(cumulativeGPA)
            .cumulativeAttendance(cumulativeAttendance)
            .totalYears(academicHistory.size())
            .generatedDate(LocalDate.now())
            .build();
        
        log.info("<== Transcript generated successfully");
        
        return ApiResponse.success("Transcript generated successfully", transcript);
    }
    
    // Helper methods
    
    private List<AcademicYearSummaryResponse> getAcademicYearSummaries(Long studentId) {
        List<StudentEnrollment> enrollments = enrollmentRepository.findByStudentIdOrderByAcademicYearStartDateDesc(studentId);
        
        return enrollments.stream()
            .map(enrollment -> {
                Long yearId = enrollment.getAcademicYear().getId();
                
                // Get exam performance
                List<StudentExamMark> yearMarks = examMarkRepository.findByStudentIdAndAcademicYearId(studentId, yearId);
                
                BigDecimal totalMarks = yearMarks.stream()
                    .map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                BigDecimal obtainedMarks = yearMarks.stream()
                    .filter(m -> m.getMarksObtained() != null)
                    .map(StudentExamMark::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                double yearPercentage = totalMarks.compareTo(BigDecimal.ZERO) > 0 ?
                    obtainedMarks.divide(totalMarks, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0;
                
                // Calculate GPA (assuming 4.0 scale)
                double gpa = yearPercentage / 25.0; // Simple conversion
                
                // Get attendance
                List<StudentAttendance> yearAttendance = attendanceRepository.findByStudentIdAndDateBetween(
                    studentId, 
                    enrollment.getAcademicYear().getStartDate(),
                    enrollment.getAcademicYear().getEndDate()
                );
                
                long totalDays = yearAttendance.size();
                long presentDays = yearAttendance.stream()
                    .filter(a -> a.getAttendanceStatus() == AttendanceStatus.PRESENT)
                    .count();
                
                double attendancePercentage = totalDays > 0 ? (double) presentDays / totalDays * 100 : 0.0;
                
                return AcademicYearSummaryResponse.builder()
                    .academicYearId(yearId)
                    .academicYear(enrollment.getAcademicYear().getYearName())
                    .gradeName(enrollment.getSection().getGrade().getGradeName())
                    .sectionName(enrollment.getSection().getSectionName())
                    .overallPercentage(yearPercentage)
                    .overallGPA(gpa)
                    .overallGrade(calculateGrade(yearPercentage))
                    .attendancePercentage(attendancePercentage)
                    .totalExams((int) yearMarks.stream()
                        .map(m -> m.getExamSchedule().getExam().getId())
                        .distinct()
                        .count())
                    .enrollmentStatus(enrollment.getEnrollmentStatus().toString())
                    .promotionStatus(enrollment.getPromotionStatus() != null ? 
                        enrollment.getPromotionStatus().toString() : null)
                    .build();
            })
            .collect(Collectors.toList());
    }
    
    private Map<String, Object> calculateOverallStatistics(Long studentId) {
        Map<String, Object> stats = new HashMap<>();
        
        // Get all marks
        List<StudentExamMark> allMarks = examMarkRepository.findByStudentId(studentId);
        
        // Calculate overall GPA
        if (!allMarks.isEmpty()) {
            double avgPercentage = allMarks.stream()
                .filter(m -> m.getMarksObtained() != null)
                .mapToDouble(m -> m.getMarksObtained()
                    .divide(m.getTotalMarks(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue())
                .average()
                .orElse(0.0);
            
            stats.put("overallGPA", avgPercentage / 25.0);
        } else {
            stats.put("overallGPA", 0.0);
        }
        
        // Calculate attendance
        List<StudentAttendance> allAttendance = attendanceRepository.findByStudentId(studentId);
        long totalDays = allAttendance.size();
        long presentDays = allAttendance.stream()
            .filter(a -> a.getAttendanceStatus() == AttendanceStatus.PRESENT)
            .count();
        
        stats.put("attendancePercentage", totalDays > 0 ? (double) presentDays / totalDays * 100 : 0.0);
        
        // Total exams
        stats.put("totalExams", (int) allMarks.stream()
            .map(m -> m.getExamSchedule().getExam().getId())
            .distinct()
            .count());
        
        // Total assignments
        List<AssignmentSubmission> submissions = submissionRepository.findByStudentId(studentId);
        stats.put("totalAssignments", submissions.size());
        
        // Identify strengths and weaknesses (top 3 and bottom 3 subjects)
        Map<String, Double> subjectAverages = allMarks.stream()
            .collect(Collectors.groupingBy(
                mark -> mark.getExamSchedule().getSectionSubject().getSubject().getSubjectName(),
                Collectors.averagingDouble(mark -> 
                    mark.getMarksObtained() != null && mark.getTotalMarks().compareTo(BigDecimal.ZERO) > 0 ?
                        mark.getMarksObtained().divide(mark.getTotalMarks(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100)).doubleValue() : 0.0
                )
            ));
        
        List<String> strengths = subjectAverages.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(3)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
        
        List<String> weaknesses = subjectAverages.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .limit(3)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
        
        stats.put("strengths", strengths);
        stats.put("weaknesses", weaknesses);
        
        return stats;
    }
    
    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C+";
        if (percentage >= 40) return "C";
        return "F";
    }
    
    private Integer calculateRank(Long studentId, Long examId) {
        List<StudentExamMark> allMarks = examMarkRepository.findByExamScheduleExamId(examId);
        
        Map<Long, BigDecimal> studentTotals = allMarks.stream()
            .collect(Collectors.groupingBy(
                mark -> mark.getStudent().getId(),
                Collectors.reducing(
                    BigDecimal.ZERO,
                    mark -> mark.getMarksObtained() != null ? mark.getMarksObtained() : BigDecimal.ZERO,
                    BigDecimal::add
                )
            ));
        
        List<Map.Entry<Long, BigDecimal>> sortedStudents = studentTotals.entrySet().stream()
            .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
            .collect(Collectors.toList());
        
        for (int i = 0; i < sortedStudents.size(); i++) {
            if (sortedStudents.get(i).getKey().equals(studentId)) {
                return i + 1;
            }
        }
        
        return null;
    }
    
    private Integer getTotalStudentsInExam(Long examId) {
        return (int) examMarkRepository.findByExamScheduleExamId(examId).stream()
            .map(mark -> mark.getStudent().getId())
            .distinct()
            .count();
    }
    
    private String calculateSubjectTrend(List<StudentExamMark> marks) {
        if (marks.size() < 2) return "STABLE";
        
        // Sort by exam date
        List<StudentExamMark> sorted = marks.stream()
            .sorted(Comparator.comparing(m -> m.getExamSchedule().getExam().getStartDate()))
            .collect(Collectors.toList());
        
        // Compare last two exams
        StudentExamMark recent = sorted.get(sorted.size() - 1);
        StudentExamMark previous = sorted.get(sorted.size() - 2);
        
        if (recent.getMarksObtained() == null || previous.getMarksObtained() == null) {
            return "STABLE";
        }
        
        double recentPercent = recent.getMarksObtained()
            .divide(recent.getTotalMarks(), 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100)).doubleValue();
        
        double previousPercent = previous.getMarksObtained()
            .divide(previous.getTotalMarks(), 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100)).doubleValue();
        
        if (recentPercent > previousPercent + 5) return "IMPROVING";
        if (recentPercent < previousPercent - 5) return "DECLINING";
        return "STABLE";
    }
    
    private List<String> generateRecommendations(
            SubjectWisePerformanceResponse subjectPerf,
            AttendanceSummaryResponse attendance,
            List<AssignmentPerformanceResponse> assignmentPerf) {
        
        List<String> recommendations = new ArrayList<>();
        
        // Attendance recommendations
        if (attendance.getAttendancePercentage() < 75) {
            recommendations.add("Attendance is below 75%. Please focus on improving attendance to meet minimum requirements.");
        } else if (attendance.getAttendancePercentage() < 85) {
            recommendations.add("Good attendance, but there's room for improvement. Aim for 90%+ attendance.");
        }
        
        // Subject performance recommendations
        if (subjectPerf.getWorstSubject() != null) {
            recommendations.add("Focus on improving performance in " + subjectPerf.getWorstSubject() + 
                ". Consider additional tutoring or practice in this subject.");
        }
        
        // Assignment recommendations
        double avgSubmissionRate = assignmentPerf.stream()
            .mapToDouble(AssignmentPerformanceResponse::getSubmissionRate)
            .average()
            .orElse(100.0);
        
        if (avgSubmissionRate < 80) {
            recommendations.add("Assignment submission rate is low. Please ensure all assignments are submitted on time.");
        }
        
        // Late submission recommendations
        long totalLate = assignmentPerf.stream()
            .mapToLong(AssignmentPerformanceResponse::getLateSubmissions)
            .sum();
        
        if (totalLate > 5) {
            recommendations.add("Multiple late submissions detected. Work on time management and submitting assignments before deadlines.");
        }
        
        // Performance trend recommendations
        if (!subjectPerf.getSubjectPerformances().isEmpty()) {
            long decliningSubjects = subjectPerf.getSubjectPerformances().stream()
                .filter(sp -> "DECLINING".equals(sp.getTrend()))
                .count();
            
            if (decliningSubjects > 2) {
                recommendations.add("Performance is declining in multiple subjects. Consider meeting with teachers to discuss improvement strategies.");
            }
        }
        
        return recommendations;
    }
}