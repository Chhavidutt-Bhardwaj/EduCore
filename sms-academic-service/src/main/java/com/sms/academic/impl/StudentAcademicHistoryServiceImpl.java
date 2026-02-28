package com.sms.academic.impl;

import com.sms.academic.enums.SubmissionStatus;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import com.sms.academic.client.AttendanceServiceClient;
import com.sms.academic.client.StudentServiceClient;
import com.sms.academic.client.dto.AttendanceSummaryDto;
import com.sms.academic.client.dto.StudentDto;
import com.sms.academic.client.dto.StudentEnrollmentDto;
import com.sms.academic.client.dto.StudentEnrollmentHistoryDto;
import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.response.*;
import com.sms.academic.model.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.StudentAcademicHistoryService;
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

    // ── Academic-service repositories (own data only) ──
    private final StudentExamMarkRepository examMarkRepository;
    private final ExamRepository examRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final ExamTypeRepository examTypeRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;

    // ── Feign clients (cross-service data) ──
    private final StudentServiceClient studentServiceClient;
    private final AttendanceServiceClient attendanceServiceClient;

    // ─────────────────────────────────────────────────────────
    // Public API methods
    // ─────────────────────────────────────────────────────────

    @Override
    public ApiResponse<StudentAcademicProfileResponse> getStudentAcademicProfile(Long studentId) {
        log.info("==> Generating academic profile for student: {}", studentId);

        StudentDto student = fetchStudentOrThrow(studentId);

        // Current enrollment via student-service
        StudentEnrollmentDto currentEnrollment = fetchCurrentEnrollment(studentId);
        String currentGrade = null, currentSection = null, currentYear = null;

        if (currentEnrollment != null) {
            Section sec = sectionRepository.findById(currentEnrollment.getSectionId()).orElse(null);
            if (sec != null) {
                currentSection = sec.getSectionName();
                Grade grade = gradeRepository.findById(sec.getGradeId()).orElse(null);
                currentGrade = grade != null ? grade.getGradeName() : null;
            }
            AcademicYear year = academicYearRepository.findById(currentEnrollment.getAcademicYearId()).orElse(null);
            currentYear = year != null ? year.getYearName() : null;
        }

        List<AcademicYearSummaryResponse> academicHistory = buildAcademicYearSummaries(studentId);
        Map<String, Object> overallStats = calculateOverallStats(studentId);

        StudentAcademicProfileResponse profile = StudentAcademicProfileResponse.builder()
                .studentId(studentId)
                .studentName(student.getFullName())
                .admissionNumber(student.getAdmissionNumber())
                .currentGrade(currentGrade)
                .currentSection(currentSection)
                .currentAcademicYear(currentYear)
                .overallGPA(new BigDecimal(overallStats.get("overallGPA").toString()))
                .overallAttendancePercentage(new BigDecimal(overallStats.get("attendancePercentage").toString()))
                .totalExamsAppeared((Integer) overallStats.get("totalExams"))
                .totalAssignmentsSubmitted((Integer) overallStats.get("totalAssignments"))
                .academicYearSummaries(academicHistory)
                .strengths((List<String>) overallStats.get("strengths"))
                .areasOfImprovement((List<String>) overallStats.get("weaknesses"))
                .build();

        log.info("<== Academic profile generated for student: {}", studentId);
        return ApiResponse.success("Student academic profile retrieved successfully", profile);
    }

    @Override
    public ApiResponse<List<AcademicYearSummaryResponse>> getStudentAcademicHistory(Long studentId) {
        log.info("==> Fetching academic history for student: {}", studentId);
        fetchStudentOrThrow(studentId); // validate existence
        List<AcademicYearSummaryResponse> history = buildAcademicYearSummaries(studentId);
        log.info("<== Academic history retrieved: {} years", history.size());
        return ApiResponse.success("Academic history retrieved successfully", history);
    }

    @Override
    public ApiResponse<TermWisePerformanceResponse> getTermWisePerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching term-wise performance for student: {}, year: {}", studentId, academicYearId);

        StudentDto student = fetchStudentOrThrow(studentId);
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));

        List<Exam> exams = examRepository.findBySchoolIdAndAcademicYearIdOrderByStartDateDesc(
                TenantContext.getTenantId(), academicYearId);

        Map<String, TermPerformance> termMap = new LinkedHashMap<>();

        for (Exam exam : exams) {
            String termName = resolveTermName(exam.getTermId());

            TermPerformance termPerf = termMap.computeIfAbsent(termName, k ->
                    TermPerformance.builder().termName(k).exams(new ArrayList<>()).build());

            List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, exam.getId());
            if (marks.isEmpty()) continue;

            BigDecimal totalMarks = marks.stream().map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal obtained = marks.stream().map(StudentExamMark::getMarksObtained)
                    .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

            double pct = calcPercentage(obtained, totalMarks);

            termPerf.getExams().add(ExamPerformanceSummary.builder()
                    .examId(exam.getId())
                    .examName(exam.getExamName())
                    .totalMarks(totalMarks)
                    .marksObtained(obtained)
                    .percentage(pct)
                    .grade(calculateGrade(pct))
                    .rank(calculateRank(studentId, exam.getId()))
                    .build());
        }

        List<TermPerformance> termPerformances = new ArrayList<>(termMap.values());
        termPerformances.forEach(tp -> {
            if (!tp.getExams().isEmpty()) {
                double avg = tp.getExams().stream()
                        .mapToDouble(ExamPerformanceSummary::getPercentage).average().orElse(0.0);
                tp.setAveragePercentage(avg);
                tp.setOverallGrade(calculateGrade(avg));
            }
        });

        log.info("<== Term-wise performance: {} terms", termPerformances.size());
        return ApiResponse.success("Term-wise performance retrieved successfully",
                TermWisePerformanceResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .academicYear(academicYear.getYearName())
                        .termPerformances(termPerformances)
                        .build());
    }

    @Override
    public ApiResponse<SubjectWisePerformanceResponse> getSubjectWisePerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching subject-wise performance for student: {}, year: {}", studentId, academicYearId);

        StudentDto student = fetchStudentOrThrow(studentId);
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));

        // Get all marks for this student in this academic year via exam ids
        List<Exam> yearExams = examRepository.findBySchoolIdAndAcademicYearIdOrderByStartDateDesc(
                TenantContext.getTenantId(), academicYearId);

        // subject name → list of marks
        Map<String, List<StudentExamMark>> subjectMarksMap = new LinkedHashMap<>();

        for (Exam exam : yearExams) {
            List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, exam.getId());
            for (StudentExamMark mark : marks) {
                String subjectName = resolveSubjectName(mark.getExamScheduleId());
                subjectMarksMap.computeIfAbsent(subjectName, k -> new ArrayList<>()).add(mark);
            }
        }

        List<SubjectPerformance> subjectPerformances = subjectMarksMap.entrySet().stream()
                .map(entry -> {
                    String subjectName = entry.getKey();
                    List<StudentExamMark> marks = entry.getValue();

                    BigDecimal total = marks.stream().map(StudentExamMark::getTotalMarks)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal obtained = marks.stream().map(StudentExamMark::getMarksObtained)
                            .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
                    double pct = calcPercentage(obtained, total);

                    double highest = marks.stream().filter(m -> m.getMarksObtained() != null)
                            .mapToDouble(m -> calcPercentage(m.getMarksObtained(), m.getTotalMarks()))
                            .max().orElse(0.0);
                    double lowest = marks.stream().filter(m -> m.getMarksObtained() != null)
                            .mapToDouble(m -> calcPercentage(m.getMarksObtained(), m.getTotalMarks()))
                            .min().orElse(0.0);

                    return SubjectPerformance.builder()
                            .subjectName(subjectName)
                            .totalExams(marks.size())
                            .averagePercentage(pct)
                            .highestMarks(highest)
                            .lowestMarks(lowest)
                            .grade(calculateGrade(pct))
                            .trend(calculateSubjectTrend(marks))
                            .build();
                })
                .sorted(Comparator.comparing(SubjectPerformance::getAveragePercentage).reversed())
                .collect(Collectors.toList());

        String bestSubject = subjectPerformances.isEmpty() ? null
                : subjectPerformances.getFirst().getSubjectName();
        String worstSubject = subjectPerformances.isEmpty() ? null
                : subjectPerformances.getLast().getSubjectName();

        log.info("<== Subject-wise performance: {} subjects", subjectPerformances.size());
        return ApiResponse.success("Subject-wise performance retrieved successfully",
                SubjectWisePerformanceResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .academicYear(academicYear.getYearName())
                        .subjectPerformances(subjectPerformances)
                        .bestSubject(bestSubject)
                        .worstSubject(worstSubject)
                        .build());
    }

    @Override
    public ApiResponse<AttendanceSummaryResponse> getAttendanceSummary(Long studentId, Long academicYearId) {
        log.info("==> Fetching attendance summary for student: {}, year: {}", studentId, academicYearId);

        StudentDto student = fetchStudentOrThrow(studentId);
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));

        // Delegate entirely to sms-attendance-service
        AttendanceSummaryDto dto = null;
        try {
            ApiResponse<AttendanceSummaryDto> resp =
                    attendanceServiceClient.getStudentAttendanceSummary(studentId, academicYearId);
            if (resp != null) dto = resp.getData();
        } catch (Exception e) {
            log.warn("Could not fetch attendance for student {}: {}", studentId, e.getMessage());
        }

        if (dto == null) {
            // Return empty summary if attendance service unavailable
            return ApiResponse.success("Attendance data unavailable",
                    AttendanceSummaryResponse.builder()
                            .studentId(studentId)
                            .studentName(student.getFullName())
                            .academicYear(academicYear.getYearName())
                            .totalDays(0).presentDays(0).absentDays(0).leaveDays(0).lateDays(0)
                            .attendancePercentage(0.0)
                            .monthlyAttendance(List.of())
                            .build());
        }

        // Map attendance-service DTO → academic-service response
        List<MonthlyAttendance> monthly = dto.getMonthlyAttendance() == null ? List.of() :
                dto.getMonthlyAttendance().stream()
                        .map(m -> MonthlyAttendance.builder()
                                .month(m.getMonth())
                                .totalDays(m.getTotalDays())
                                .presentDays(m.getPresentDays())
                                .percentage(m.getPercentage())
                                .build())
                        .collect(Collectors.toList());

        log.info("<== Attendance summary: {}%", dto.getAttendancePercentage());
        return ApiResponse.success("Attendance summary retrieved successfully",
                AttendanceSummaryResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .academicYear(academicYear.getYearName())
                        .totalDays(dto.getTotalDays())
                        .presentDays(dto.getPresentDays())
                        .absentDays(dto.getAbsentDays())
                        .leaveDays(dto.getLeaveDays())
                        .lateDays(dto.getLateDays())
                        .attendancePercentage(dto.getAttendancePercentage())
                        .monthlyAttendance(monthly)
                        .build());
    }

    @Override
    public ApiResponse<List<ExamPerformanceResponse>> getExamPerformanceHistory(Long studentId) {
        log.info("==> Fetching exam performance history for student: {}", studentId);

        fetchStudentOrThrow(studentId);
        Long schoolId = TenantContext.getTenantId();

        // Get all exams across all academic years for this school
        // Then filter to only those where this student has marks
        List<Exam> allExams = examRepository.findPublishedExams(schoolId);

        List<ExamPerformanceResponse> performances = new ArrayList<>();

        for (Exam exam : allExams) {
            List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, exam.getId());
            if (marks.isEmpty()) continue;

            BigDecimal totalMarks = marks.stream().map(StudentExamMark::getTotalMarks)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal obtained = marks.stream().map(StudentExamMark::getMarksObtained)
                    .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            double pct = calcPercentage(obtained, totalMarks);

            ExamType examType = examTypeRepository.findById(exam.getExamTypeId()).orElse(null);
            AcademicYear year = academicYearRepository.findById(exam.getAcademicYearId()).orElse(null);
            String termName = resolveTermName(exam.getTermId());

            // Subject breakdown
            List<SubjectMark> subjectMarks = new ArrayList<>();
            for (StudentExamMark mark : marks) {
                String subjectName = resolveSubjectName(mark.getExamScheduleId());
                subjectMarks.add(SubjectMark.builder()
                        .subjectName(subjectName)
                        .totalMarks(mark.getTotalMarks())
                        .marksObtained(mark.getMarksObtained())
                        .percentage(calcPercentage(mark.getMarksObtained(), mark.getTotalMarks()))
                        .grade(mark.getGradeLetter())
                        .build());
            }

            performances.add(ExamPerformanceResponse.builder()
                    .examId(exam.getId())
                    .examName(exam.getExamName())
                    .examType(examType != null ? examType.getExamTypeName() : null)
                    .academicYear(year != null ? year.getYearName() : null)
                    .termName(termName)
                    .examDate(exam.getStartDate())
                    .totalMarks(totalMarks)
                    .marksObtained(obtained)
                    .percentage(pct)
                    .overallGrade(calculateGrade(pct))
                    .rank(calculateRank(studentId, exam.getId()))
                    .totalStudents(countDistinctStudentsInExam(exam.getId()))
                    .subjectMarks(subjectMarks)
                    .build());
        }

        // Sort by exam date descending
        performances.sort(Comparator.comparing(ExamPerformanceResponse::getExamDate,
                Comparator.nullsLast(Comparator.reverseOrder())));

        log.info("<== Exam performance history: {} exams", performances.size());
        return ApiResponse.success("Exam performance history retrieved successfully", performances);
    }

    @Override
    public ApiResponse<List<AssignmentPerformanceResponse>> getAssignmentPerformance(Long studentId, Long academicYearId) {
        log.info("==> Fetching assignment performance for student: {}, year: {}", studentId, academicYearId);
        fetchStudentOrThrow(studentId);

        // Get all submissions for this student
        List<AssignmentSubmission> submissions = submissionRepository.findByStudentId(studentId);

        // Filter to current academic year by joining with assignment → sectionSubject → academicYear
        // Group by subject
        Map<String, List<AssignmentSubmission>> bySubject = new LinkedHashMap<>();

        for (AssignmentSubmission sub : submissions) {
            Assignment assignment = assignmentRepository.findById(sub.getAssignmentId()).orElse(null);
            if (assignment == null) continue;

            SectionSubject ss = sectionSubjectRepository.findById(assignment.getSectionSubjectId()).orElse(null);
            if (ss == null || !ss.getAcademicYearId().equals(academicYearId)) continue;

            String subjectName = subjectRepository.findById(ss.getSubjectId())
                    .map(Subject::getSubjectName).orElse("Unknown");
            bySubject.computeIfAbsent(subjectName, k -> new ArrayList<>()).add(sub);
        }

        List<AssignmentPerformanceResponse> performances = bySubject.entrySet().stream()
                .map(entry -> {
                    List<AssignmentSubmission> subs = entry.getValue();
                    int total = subs.size();
                    long submitted = subs.stream().filter(s -> s.getStatus() != SubmissionStatus.PENDING).count();
                    long graded = subs.stream().filter(s -> s.getStatus() == SubmissionStatus.GRADED).count();
                    long late = subs.stream().filter(s -> s.getStatus() == SubmissionStatus.LATE).count();

                    double avgScore = subs.stream()
                            .filter(s -> s.getMarksObtained() != null)
                            .mapToDouble(s -> {
                                Assignment a = assignmentRepository.findById(s.getAssignmentId()).orElse(null);
                                if (a == null || a.getMaxMarks() == null
                                        || a.getMaxMarks().compareTo(BigDecimal.ZERO) == 0) return 0.0;
                                return s.getMarksObtained()
                                        .divide(a.getMaxMarks(), 4, RoundingMode.HALF_UP)
                                        .multiply(BigDecimal.valueOf(100)).doubleValue();
                            })
                            .average().orElse(0.0);

                    return AssignmentPerformanceResponse.builder()
                            .subjectName(entry.getKey())
                            .totalAssignments(total)
                            .submittedAssignments((int) submitted)
                            .gradedAssignments((int) graded)
                            .lateSubmissions((int) late)
                            .averageScore(avgScore)
                            .submissionRate(total > 0 ? (double) submitted / total * 100 : 0.0)
                            .build();
                })
                .collect(Collectors.toList());

        log.info("<== Assignment performance: {} subjects", performances.size());
        return ApiResponse.success("Assignment performance retrieved successfully", performances);
    }

    @Override
    public ApiResponse<StudentRankingResponse> getStudentRanking(Long studentId, Long examId) {
        log.info("==> Calculating student ranking for student: {}, exam: {}", studentId, examId);

        StudentDto student = fetchStudentOrThrow(studentId);
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        List<StudentExamMark> allMarks = studentExamMarkRepository_findAllByExamId(examId);

        // Total per student
        Map<Long, BigDecimal> studentTotals = new LinkedHashMap<>();
        for (StudentExamMark mark : allMarks) {
            if (mark.getIsAbsent() || mark.getMarksObtained() == null) continue;
            studentTotals.merge(mark.getStudentId(), mark.getMarksObtained(), BigDecimal::add);
        }

        List<Map.Entry<Long, BigDecimal>> ranked = studentTotals.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .toList();

        int rank = 0;
        BigDecimal studentTotal = studentTotals.getOrDefault(studentId, BigDecimal.ZERO);
        for (int i = 0; i < ranked.size(); i++) {
            if (ranked.get(i).getKey().equals(studentId)) {
                rank = i + 1;
                break;
            }
        }

        // Top 3
        List<StudentRankInfo> topStudents = ranked.stream().limit(3).map(entry -> {
            String name = "Student #" + entry.getKey();
            String admNo = null;
            try {
                StudentDto s = fetchStudent(entry.getKey());
                if (s != null) { name = s.getFullName(); admNo = s.getAdmissionNumber(); }
            } catch (Exception ignored) {}
            return StudentRankInfo.builder()
                    .studentId(entry.getKey())
                    .studentName(name)
                    .admissionNumber(admNo)
                    .totalMarks(entry.getValue())
                    .build();
        }).collect(Collectors.toList());

        double percentile = !ranked.isEmpty()
                ? (double) (ranked.size() - rank + 1) / ranked.size() * 100 : 0.0;

        log.info("<== Ranking: {}/{}", rank, ranked.size());
        return ApiResponse.success("Student ranking retrieved successfully",
                StudentRankingResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .examId(examId)
                        .examName(exam.getExamName())
                        .rank(rank)
                        .totalStudents(ranked.size())
                        .totalMarks(studentTotal)
                        .topStudents(topStudents)
                        .percentile(percentile)
                        .build());
    }

    @Override
    public ApiResponse<StudentProgressReportResponse> generateProgressReport(Long studentId, Long academicYearId) {
        log.info("==> Generating progress report for student: {}, year: {}", studentId, academicYearId);

        StudentDto student = fetchStudentOrThrow(studentId);
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", academicYearId.toString()));

        TermWisePerformanceResponse termPerf = getTermWisePerformance(studentId, academicYearId).getData();
        SubjectWisePerformanceResponse subjectPerf = getSubjectWisePerformance(studentId, academicYearId).getData();
        AttendanceSummaryResponse attendance = getAttendanceSummary(studentId, academicYearId).getData();
        List<AssignmentPerformanceResponse> assignmentPerf = getAssignmentPerformance(studentId, academicYearId).getData();

        List<String> recommendations = generateRecommendations(subjectPerf, attendance, assignmentPerf);

        log.info("<== Progress report generated");
        return ApiResponse.success("Progress report generated successfully",
                StudentProgressReportResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .admissionNumber(student.getAdmissionNumber())
                        .academicYear(academicYear.getYearName())
                        .termWisePerformance(termPerf)
                        .subjectWisePerformance(subjectPerf)
                        .attendanceSummary(attendance)
                        .assignmentPerformance(assignmentPerf)
                        .recommendations(recommendations)
                        .generatedDate(LocalDate.now())
                        .build());
    }

    @Override
    public ApiResponse<StudentTranscriptResponse> generateTranscript(Long studentId) {
        log.info("==> Generating transcript for student: {}", studentId);

        StudentDto student = fetchStudentOrThrow(studentId);
        List<AcademicYearSummaryResponse> history = buildAcademicYearSummaries(studentId);

        double cumGPA = history.stream().mapToDouble(AcademicYearSummaryResponse::getOverallGPA).average().orElse(0.0);
        double cumAttendance = history.stream().mapToDouble(AcademicYearSummaryResponse::getAttendancePercentage).average().orElse(0.0);

        log.info("<== Transcript generated: {} years", history.size());
        return ApiResponse.success("Transcript generated successfully",
                StudentTranscriptResponse.builder()
                        .studentId(studentId)
                        .studentName(student.getFullName())
                        .admissionNumber(student.getAdmissionNumber())
                        .academicHistory(history)
                        .cumulativeGPA(cumGPA)
                        .cumulativeAttendance(cumAttendance)
                        .totalYears(history.size())
                        .generatedDate(LocalDate.now())
                        .build());
    }

    // ─────────────────────────────────────────────────────────
    // Private helpers
    // ─────────────────────────────────────────────────────────

    private List<AcademicYearSummaryResponse> buildAcademicYearSummaries(Long studentId) {
        // Get enrollment history from student-service
        StudentEnrollmentHistoryDto history = null;
        try {
            ApiResponse<StudentEnrollmentHistoryDto> resp = studentServiceClient.getEnrollmentHistory(studentId);
            if (resp != null) history = resp.getData();
        } catch (Exception e) {
            log.warn("Could not fetch enrollment history for student {}: {}", studentId, e.getMessage());
        }

        if (history == null || history.getEnrollments() == null) return List.of();

        List<AcademicYearSummaryResponse> summaries = new ArrayList<>();

        for (StudentEnrollmentHistoryDto.EnrollmentRecord enrollment : history.getEnrollments()) {
            Long yearId = enrollment.getAcademicYearId();
            AcademicYear year = academicYearRepository.findById(yearId).orElse(null);
            if (year == null) continue;

            Section section = sectionRepository.findById(enrollment.getSectionId()).orElse(null);
            Grade grade = section != null ? gradeRepository.findById(section.getGradeId()).orElse(null) : null;

            // Exam performance for this year
            List<Exam> yearExams = examRepository.findBySchoolIdAndAcademicYearIdOrderByStartDateDesc(
                    TenantContext.getTenantId(), yearId);

            BigDecimal totalMarks = BigDecimal.ZERO, obtained = BigDecimal.ZERO;
            Set<Long> examIds = new HashSet<>();
            for (Exam exam : yearExams) {
                List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, exam.getId());
                if (!marks.isEmpty()) examIds.add(exam.getId());
                for (StudentExamMark mark : marks) {
                    totalMarks = totalMarks.add(mark.getTotalMarks());
                    if (mark.getMarksObtained() != null) obtained = obtained.add(mark.getMarksObtained());
                }
            }

            double yearPct = calcPercentage(obtained, totalMarks);
            double gpa = Math.min(4.0, yearPct / 25.0);

            // Attendance from sms-attendance-service
            double attendancePct = 0.0;
            try {
                ApiResponse<AttendanceSummaryDto> attResp =
                        attendanceServiceClient.getStudentAttendanceSummary(studentId, yearId);
                if (attResp != null && attResp.getData() != null)
                    attendancePct = attResp.getData().getAttendancePercentage();
            } catch (Exception e) {
                log.debug("Attendance unavailable for student {} year {}: {}", studentId, yearId, e.getMessage());
            }

            summaries.add(AcademicYearSummaryResponse.builder()
                    .academicYearId(yearId)
                    .academicYear(year.getYearName())
                    .gradeName(grade != null ? grade.getGradeName() : null)
                    .sectionName(section != null ? section.getSectionName() : null)
                    .overallPercentage(yearPct)
                    .overallGPA(gpa)
                    .overallGrade(calculateGrade(yearPct))
                    .attendancePercentage(attendancePct)
                    .totalExams(examIds.size())
                    .enrollmentStatus(enrollment.getEnrollmentStatus())
                    .promotionStatus(enrollment.getPromotionStatus())
                    .build());
        }

        return summaries;
    }

    private Map<String, Object> calculateOverallStats(Long studentId) {
        Map<String, Object> stats = new HashMap<>();

        List<StudentExamMark> allMarks = examMarkRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        double avgPct = allMarks.stream()
                .filter(m -> m.getMarksObtained() != null && m.getTotalMarks().compareTo(BigDecimal.ZERO) > 0)
                .mapToDouble(m -> calcPercentage(m.getMarksObtained(), m.getTotalMarks()))
                .average().orElse(0.0);

        stats.put("overallGPA", Math.min(4.0, avgPct / 25.0));

        // Count distinct exams
        Set<Long> examIds = new HashSet<>();
        for (StudentExamMark mark : allMarks) {
            examScheduleRepository.findById(mark.getExamScheduleId()).ifPresent(schedule -> examIds.add(schedule.getExamId()));
        }
        stats.put("totalExams", examIds.size());

        // Assignments
        stats.put("totalAssignments", submissionRepository.findByStudentId(studentId).size());

        // Attendance — try to get from attendance service (overall; no specific year)
        stats.put("attendancePercentage", 0.0); // Populated per-year in summaries

        // Subject strengths/weaknesses
        Map<String, Double> subjectAvg = new LinkedHashMap<>();
        for (StudentExamMark mark : allMarks) {
            if (mark.getMarksObtained() == null) continue;
            String subjectName = resolveSubjectName(mark.getExamScheduleId());
            double pct = calcPercentage(mark.getMarksObtained(), mark.getTotalMarks());
            subjectAvg.merge(subjectName, pct, (a, b) -> (a + b) / 2);
        }

        stats.put("strengths", subjectAvg.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3).map(Map.Entry::getKey).collect(Collectors.toList()));

        stats.put("weaknesses", subjectAvg.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3).map(Map.Entry::getKey).collect(Collectors.toList()));

        return stats;
    }

    /** Resolve subject name from an examScheduleId without chained entity navigation */
    private String resolveSubjectName(Long examScheduleId) {
        ExamSchedule schedule = examScheduleRepository.findById(examScheduleId).orElse(null);
        if (schedule == null) return "Unknown";
        SectionSubject ss = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
        if (ss == null) return "Unknown";
        return subjectRepository.findById(ss.getSubjectId()).map(Subject::getSubjectName).orElse("Unknown");
    }

    /** Resolve term name from termId (null-safe) */
    private String resolveTermName(Long termId) {
        if (termId == null) return "General";
        return termRepository.findById(termId).map(Term::getTermName).orElse("General");
    }

    /** All marks for an exam (across all schedules) */
    private List<StudentExamMark> studentExamMarkRepository_findAllByExamId(Long examId) {
        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);
        List<StudentExamMark> all = new ArrayList<>();
        for (ExamSchedule s : schedules) {
            all.addAll(examMarkRepository.findByExamScheduleId(s.getId()));
        }
        return all;
    }

    private int countDistinctStudentsInExam(Long examId) {
        return (int) studentExamMarkRepository_findAllByExamId(examId).stream()
                .map(StudentExamMark::getStudentId).distinct().count();
    }

    private int calculateRank(Long studentId, Long examId) {
        List<StudentExamMark> allMarks = studentExamMarkRepository_findAllByExamId(examId);
        Map<Long, BigDecimal> totals = new HashMap<>();
        for (StudentExamMark m : allMarks) {
            if (m.getIsAbsent() || m.getMarksObtained() == null) continue;
            totals.merge(m.getStudentId(), m.getMarksObtained(), BigDecimal::add);
        }
        List<Long> ranked = totals.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .map(Map.Entry::getKey).toList();
        int idx = ranked.indexOf(studentId);
        return idx >= 0 ? idx + 1 : 0;
    }

    private String calculateSubjectTrend(List<StudentExamMark> marks) {
        if (marks.size() < 2) return "STABLE";
        // Sort by examScheduleId as a proxy for time (higher id = more recent)
        List<StudentExamMark> sorted = marks.stream()
                .sorted(Comparator.comparing(StudentExamMark::getExamScheduleId))
                .toList();
        StudentExamMark prev = sorted.get(sorted.size() - 2);
        StudentExamMark recent = sorted.getLast();
        if (prev.getMarksObtained() == null || recent.getMarksObtained() == null) return "STABLE";
        double prevPct = calcPercentage(prev.getMarksObtained(), prev.getTotalMarks());
        double recentPct = calcPercentage(recent.getMarksObtained(), recent.getTotalMarks());
        if (recentPct > prevPct + 5) return "IMPROVING";
        if (recentPct < prevPct - 5) return "DECLINING";
        return "STABLE";
    }

    private String calculateGrade(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C+";
        if (pct >= 40) return "C";
        return "F";
    }

    private double calcPercentage(BigDecimal obtained, BigDecimal total) {
        if (obtained == null || total == null || total.compareTo(BigDecimal.ZERO) == 0) return 0.0;
        return obtained.divide(total, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
    }

    private StudentDto fetchStudentOrThrow(Long studentId) {
        StudentDto student = fetchStudent(studentId);
        if (student == null) throw new ResourceNotFoundException("Student", studentId.toString());
        return student;
    }

    private StudentDto fetchStudent(Long studentId) {
        try {
            ApiResponse<StudentDto> resp = studentServiceClient.getStudentById(studentId);
            return resp != null ? resp.getData() : null;
        } catch (Exception e) {
            log.warn("Could not fetch student {}: {}", studentId, e.getMessage());
            return null;
        }
    }

    private StudentEnrollmentDto fetchCurrentEnrollment(Long studentId) {
        try {
            ApiResponse<StudentEnrollmentDto> resp = studentServiceClient.getCurrentEnrollment(studentId);
            return resp != null ? resp.getData() : null;
        } catch (Exception e) {
            log.warn("Could not fetch enrollment for student {}: {}", studentId, e.getMessage());
            return null;
        }
    }

    private List<String> generateRecommendations(SubjectWisePerformanceResponse subjectPerf,
            AttendanceSummaryResponse attendance, List<AssignmentPerformanceResponse> assignmentPerf) {
        List<String> rec = new ArrayList<>();
        if (attendance != null && attendance.getAttendancePercentage() < 75) {
            rec.add("Attendance is below 75%. Focus on improving attendance to meet minimum requirements.");
        } else if (attendance != null && attendance.getAttendancePercentage() < 85) {
            rec.add("Good attendance, but aim for 90%+ attendance.");
        }
        if (subjectPerf != null && subjectPerf.getWorstSubject() != null) {
            rec.add("Focus on improving performance in " + subjectPerf.getWorstSubject() + ".");
        }
        if (assignmentPerf != null) {
            double avgRate = assignmentPerf.stream()
                    .mapToDouble(AssignmentPerformanceResponse::getSubmissionRate).average().orElse(100.0);
            if (avgRate < 80) rec.add("Assignment submission rate is low. Ensure all assignments are submitted on time.");
            long totalLate = assignmentPerf.stream()
                    .mapToLong(AssignmentPerformanceResponse::getLateSubmissions).sum();
            if (totalLate > 5) rec.add("Multiple late submissions detected. Work on time management.");
        }
        if (subjectPerf != null) {
            long declining = subjectPerf.getSubjectPerformances().stream()
                    .filter(sp -> "DECLINING".equals(sp.getTrend())).count();
            if (declining > 2) rec.add("Performance is declining in multiple subjects. Discuss improvement strategies with teachers.");
        }
        return rec;
    }
}