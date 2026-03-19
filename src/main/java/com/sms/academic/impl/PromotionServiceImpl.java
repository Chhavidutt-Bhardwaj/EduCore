package com.sms.academic.impl;

import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import com.sms.academic.client.StudentServiceClient;
import com.sms.academic.client.dto.StudentDto;
import com.sms.academic.client.dto.StudentEnrollmentDto;
import com.sms.academic.dto.request.BulkPromoteRequest;
import com.sms.academic.dto.request.PromoteStudentRequest;
import com.sms.academic.dto.response.*;
import com.sms.academic.model.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.PromotionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PromotionServiceImpl implements PromotionService {

    private final SectionRepository sectionRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearRepository academicYearRepository;
    private final ExamRepository examRepository;
    private final StudentExamMarkRepository examMarkRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final StudentServiceClient studentServiceClient;

    @Override
    @Transactional
    public ApiResponse<PromotionResponse> promoteStudent(PromoteStudentRequest request, Long promotedBy) {
        log.info("==> Promoting student: {}, status: {}", request.getStudentId(), request.getPromotionStatus());

        validatePromotionStatus(request.getPromotionStatus());

        Section toSection = sectionRepository.findById(request.getToSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section", request.getToSectionId().toString()));

        AcademicYear toYear = academicYearRepository.findById(request.getToAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", request.getToAcademicYearId().toString()));

        Grade toGrade = gradeRepository.findById(toSection.getGradeId())
                .orElseThrow(() -> new ResourceNotFoundException("Grade", toSection.getGradeId().toString()));

        // Fetch student info
        StudentDto student = fetchStudent(request.getStudentId());

        // Check eligibility unless forced
        List<String> eligibilityIssues = List.of();
        if (!Boolean.TRUE.equals(request.getForcePromote()) && "PROMOTED".equals(request.getPromotionStatus())) {
            eligibilityIssues = checkStudentEligibility(request.getStudentId(), request.getExamId(), 75.0);
            if (!eligibilityIssues.isEmpty()) {
                throw new InvalidRequestException(
                        "Student is not eligible for promotion: " + String.join("; ", eligibilityIssues)
                        + ". Use forcePromote=true to override.");
            }
        }

        // Calculate exam stats for response
        double examPercentage = getStudentExamPercentage(request.getStudentId(), request.getExamId());

        // Get current enrollment info for response
        String fromGrade = null, fromSection = null, fromYear = null;
        try {
            ApiResponse<StudentEnrollmentDto> enrollResp = studentServiceClient.getCurrentEnrollment(request.getStudentId());
            if (enrollResp != null && enrollResp.getData() != null) {
                StudentEnrollmentDto en = enrollResp.getData();
                Section curSection = sectionRepository.findById(en.getSectionId()).orElse(null);
                if (curSection != null) {
                    fromSection = curSection.getSectionName();
                    Grade curGrade = gradeRepository.findById(curSection.getGradeId()).orElse(null);
                    fromGrade = curGrade != null ? curGrade.getGradeName() : null;
                }
                AcademicYear curYear = academicYearRepository.findById(en.getAcademicYearId()).orElse(null);
                fromYear = curYear != null ? curYear.getYearName() : null;
            }
        } catch (Exception e) {
            log.warn("Could not fetch current enrollment: {}", e.getMessage());
        }

        // Call student-service to create the new enrollment
        StudentEnrollmentDto promotionDto = new StudentEnrollmentDto();
        promotionDto.setStudentId(request.getStudentId());
        promotionDto.setSectionId(request.getToSectionId());
        promotionDto.setAcademicYearId(request.getToAcademicYearId());
        promotionDto.setEnrollmentDate(java.time.LocalDate.now());
        promotionDto.setEnrollmentStatus("ACTIVE");
        promotionDto.setPromotionStatus(request.getPromotionStatus());
        promotionDto.setRemarks(request.getRemarks());

        try {
            studentServiceClient.promoteStudent(request.getStudentId(), promotionDto);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update enrollment in student-service: " + e.getMessage(), e);
        }

        PromotionResponse response = PromotionResponse.builder()
                .studentId(request.getStudentId())
                .studentName(student != null ? student.getFullName() : "Student #" + request.getStudentId())
                .admissionNumber(student != null ? student.getAdmissionNumber() : null)
                .fromGrade(fromGrade)
                .fromSection(fromSection)
                .fromAcademicYear(fromYear)
                .toGrade(toGrade.getGradeName())
                .toSection(toSection.getSectionName())
                .toAcademicYear(toYear.getYearName())
                .promotionStatus(request.getPromotionStatus())
                .examPercentage(examPercentage)
                .remarks(request.getRemarks())
                .promotedAt(LocalDateTime.now())
                .build();

        log.info("<== Student {} {} successfully", request.getStudentId(), request.getPromotionStatus());
        return ApiResponse.success("Student " + request.getPromotionStatus().toLowerCase() + " successfully", response);
    }

    @Override
    @Transactional
    public ApiResponse<BulkPromotionResult> bulkPromoteSection(BulkPromoteRequest request, Long promotedBy) {
        log.info("==> Bulk promoting section: {} to section: {}", request.getFromSectionId(), request.getToSectionId());

        Section fromSection = sectionRepository.findById(request.getFromSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("From Section", request.getFromSectionId().toString()));

        Section toSection = sectionRepository.findById(request.getToSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("To Section", request.getToSectionId().toString()));

        AcademicYear toYear = academicYearRepository.findById(request.getToAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("To Academic Year", request.getToAcademicYearId().toString()));

        // Fetch all students in current section
        List<StudentDto> students = new ArrayList<>();
        try {
            ApiResponse<List<StudentDto>> resp = studentServiceClient.getStudentsBySection(
                    request.getFromSectionId(), request.getFromAcademicYearId());
            if (resp != null && resp.getData() != null) students = resp.getData();
        } catch (Exception e) {
            log.error("Could not fetch students for section {}: {}", request.getFromSectionId(), e.getMessage());
            throw new RuntimeException("Failed to fetch students from student-service: " + e.getMessage());
        }

        if (students.isEmpty()) {
            return ApiResponse.success("No students found in this section", BulkPromotionResult.builder()
                    .totalProcessed(0).promoted(0).detained(0).failed(0)
                    .results(List.of()).errors(List.of()).build());
        }

        Set<Long> detainedIds = new HashSet<>(request.getDetainedStudentIds());
        List<PromotionResponse> results = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int promotedCount = 0, detainedCount = 0, failedCount = 0;

        for (StudentDto student : students) {
            try {
                String promotionStatus;

                if (detainedIds.contains(student.getId())) {
                    promotionStatus = "DETAINED";
                } else if (Boolean.TRUE.equals(request.getForcePromoteAll())) {
                    promotionStatus = "PROMOTED";
                } else {
                    // Auto-determine based on eligibility
                    List<String> issues = checkStudentEligibility(
                            student.getId(), request.getExamId(), request.getMinAttendancePercentage());
                    promotionStatus = issues.isEmpty() ? "PROMOTED" : "DETAINED";
                }

                PromoteStudentRequest singleRequest = new PromoteStudentRequest();
                singleRequest.setStudentId(student.getId());
                singleRequest.setExamId(request.getExamId());
                singleRequest.setToSectionId(request.getToSectionId());
                singleRequest.setToAcademicYearId(request.getToAcademicYearId());
                singleRequest.setPromotionStatus(promotionStatus);
                singleRequest.setRemarks(request.getRemarks());
                singleRequest.setForcePromote(true); // already checked above

                ApiResponse<PromotionResponse> res = promoteStudent(singleRequest, promotedBy);
                results.add(res.getData());

                if ("PROMOTED".equals(promotionStatus)) promotedCount++;
                else detainedCount++;

            } catch (Exception e) {
                log.error("Failed to promote student {}: {}", student.getId(), e.getMessage());
                errors.add("Student " + student.getId() + " (" + student.getFullName() + "): " + e.getMessage());
                failedCount++;
            }
        }

        BulkPromotionResult result = BulkPromotionResult.builder()
                .totalProcessed(students.size())
                .promoted(promotedCount)
                .detained(detainedCount)
                .failed(failedCount)
                .results(results)
                .errors(errors)
                .build();

        log.info("<== Bulk promotion complete: {} promoted, {} detained, {} failed",
                promotedCount, detainedCount, failedCount);
        return ApiResponse.success("Bulk promotion completed", result);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<PromotionEligibilityResponse> checkEligibility(
            Long sectionId, Long examId, Double minAttendancePct) {
        log.info("==> Checking promotion eligibility for section: {}", sectionId);

        if (minAttendancePct == null) minAttendancePct = 75.0;

        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        AcademicYear year = academicYearRepository.findById(exam.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", exam.getAcademicYearId().toString()));

        Grade grade = gradeRepository.findById(section.getGradeId())
                .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));

        List<StudentDto> students = new ArrayList<>();
        try {
            ApiResponse<List<StudentDto>> resp = studentServiceClient.getStudentsBySection(sectionId, year.getId());
            if (resp != null && resp.getData() != null) students = resp.getData();
        } catch (Exception e) {
            log.warn("Could not fetch students: {}", e.getMessage());
        }

        final double finalMinPct = minAttendancePct;
        List<PromotionEligibilityResponse.StudentEligibility> eligibilities = new ArrayList<>();

        for (StudentDto student : students) {
            List<String> issues = checkStudentEligibility(student.getId(), examId, finalMinPct);
            double examPct = getStudentExamPercentage(student.getId(), examId);
            int[] subjectCounts = getSubjectPassCounts(student.getId(), examId);

            eligibilities.add(PromotionEligibilityResponse.StudentEligibility.builder()
                    .studentId(student.getId())
                    .studentName(student.getFullName())
                    .admissionNumber(student.getAdmissionNumber())
                    .examPercentage(examPct)
                    .attendancePercentage(null) // attendance is in sms-attendance-service
                    .subjectsPassed(subjectCounts[0])
                    .totalSubjects(subjectCounts[1])
                    .isEligible(issues.isEmpty())
                    .failureReasons(issues)
                    .build());
        }

        long eligibleCount = eligibilities.stream().filter(PromotionEligibilityResponse.StudentEligibility::getIsEligible).count();

        PromotionEligibilityResponse response = PromotionEligibilityResponse.builder()
                .sectionId(sectionId)
                .sectionName(section.getSectionName())
                .gradeName(grade.getGradeName())
                .academicYear(year.getYearName())
                .totalStudents(students.size())
                .eligibleCount((int) eligibleCount)
                .ineligibleCount(students.size() - (int) eligibleCount)
                .students(eligibilities)
                .build();

        log.info("<== Eligibility check: {}/{} eligible", eligibleCount, students.size());
        return ApiResponse.success("Eligibility check completed", response);
    }

    // ─── Private helpers ───

    private List<String> checkStudentEligibility(Long studentId, Long examId, double minAttendancePct) {
        List<String> issues = new ArrayList<>();

        // Check exam results — must have passed all subjects
        List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, examId);
        if (marks.isEmpty()) {
            issues.add("No exam marks found. Student may not have appeared in exam.");
            return issues;
        }

        for (StudentExamMark mark : marks) {
            if (Boolean.TRUE.equals(mark.getIsAbsent())) {
                issues.add("Absent in one or more subjects");
                break;
            }
            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
            if (schedule != null && mark.getMarksObtained() != null
                    && mark.getMarksObtained().compareTo(schedule.getPassingMarks()) < 0) {
                SectionSubject ss = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
                String subName = ss != null
                        ? subjectRepository.findById(ss.getSubjectId()).map(Subject::getSubjectName).orElse("a subject")
                        : "a subject";
                issues.add("Failed in " + subName);
            }
        }

        // Note: Attendance check is intentionally skipped here because attendance 
        // data lives in sms-attendance-service. The caller should pass attendance 
        // data from that service for a complete check. We log a warning instead.
        log.debug("Note: Attendance eligibility check requires data from sms-attendance-service for student {}", studentId);

        return issues;
    }

    private double getStudentExamPercentage(Long studentId, Long examId) {
        List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, examId);
        if (marks.isEmpty()) return 0.0;

        BigDecimal total = BigDecimal.ZERO, obtained = BigDecimal.ZERO;
        for (StudentExamMark mark : marks) {
            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
            if (schedule == null || mark.getIsAbsent()) continue;
            total = total.add(schedule.getTotalMarks());
            if (mark.getMarksObtained() != null) obtained = obtained.add(mark.getMarksObtained());
        }
        return total.compareTo(BigDecimal.ZERO) > 0
                ? obtained.divide(total, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;
    }

    private int[] getSubjectPassCounts(Long studentId, Long examId) {
        List<StudentExamMark> marks = examMarkRepository.findByStudentIdAndExamId(studentId, examId);
        int passed = 0, total = marks.size();
        for (StudentExamMark mark : marks) {
            if (mark.getIsAbsent() || mark.getMarksObtained() == null) continue;
            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
            if (schedule != null && mark.getMarksObtained().compareTo(schedule.getPassingMarks()) >= 0) passed++;
        }
        return new int[]{passed, total};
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

    private void validatePromotionStatus(String status) {
        if (!"PROMOTED".equals(status) && !"DETAINED".equals(status)) {
            throw new InvalidRequestException("promotionStatus must be PROMOTED or DETAINED");
        }
    }
}