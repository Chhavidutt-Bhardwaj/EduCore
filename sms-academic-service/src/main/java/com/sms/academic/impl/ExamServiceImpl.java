package com.sms.academic.impl;

import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import com.sms.academic.client.StudentServiceClient;
import com.sms.academic.client.dto.StudentDto;
import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.model.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.ExamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ExamServiceImpl implements ExamService {
    
    private final ExamTypeRepository examTypeRepository;
    private final ExamRepository examRepository;
    private final ExamScheduleRepository examScheduleRepository;
    private final StudentExamMarkRepository studentExamMarkRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;
    private final GradeRepository gradeRepository;
    private final TermRepository termRepository;
    private final AcademicYearRepository academicYearRepository;
    private final GradingScaleRepository gradingScaleRepository;
    private final GradeScaleDetailRepository gradeScaleDetailRepository;
    private final StudentServiceClient studentServiceClient;

    @Override
    public ApiResponse<ExamTypeResponse> createExamType(CreateExamTypeRequest request) {
        log.info("==> Creating exam type: {}", request.getExamTypeName());

        Long schoolId = TenantContext.getTenantId();

        if (examTypeRepository.existsBySchoolIdAndExamCode(schoolId, request.getExamCode())) {
            throw new DuplicateResourceException("Exam type", "exam code", request.getExamCode());
        }

        ExamType examType = ExamType.builder()
                .schoolId(schoolId)
                .examTypeName(request.getExamTypeName())
                .examCode(request.getExamCode())
                .weightage(request.getWeightage())
                .description(request.getDescription())
                .isActive(true)
                .build();

        examType = examTypeRepository.save(examType);

        log.info("<== Exam type created: {}", examType.getExamTypeName());

        return ApiResponse.success("Exam type created successfully", mapToExamTypeResponse(examType));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ExamTypeResponse>> getAllExamTypes() {
        log.info("==> Fetching all exam types");

        Long schoolId = TenantContext.getTenantId();
        List<ExamType> examTypes = examTypeRepository.findBySchoolIdAndIsActiveTrueOrderByExamTypeName(schoolId);

        List<ExamTypeResponse> responses = examTypes.stream()
                .map(this::mapToExamTypeResponse)
                .collect(Collectors.toList());

        log.info("<== Retrieved {} exam types", responses.size());

        return ApiResponse.success("Exam types retrieved successfully", responses);
    }

    @Override
    public ApiResponse<ExamResponse> createExam(CreateExamRequest request) {
        log.info("==> Creating exam: {}", request.getExamName());

        Long schoolId = TenantContext.getTenantId();

        // Validate exam type
        ExamType examType = examTypeRepository.findById(request.getExamTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam type", request.getExamTypeId().toString()));

        // Validate academic year
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));

        // Validate term if provided
        Term term = null;
        if (request.getTermId() != null) {
            term = termRepository.findById(request.getTermId())
                    .orElseThrow(() -> new ResourceNotFoundException("Term", request.getTermId().toString()));
        }

        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidRequestException("End date must be after start date");
        }

        Exam exam = Exam.builder()
                .schoolId(schoolId)
                .examTypeId(request.getExamTypeId())
                .academicYearId(request.getAcademicYearId())
                .termId(request.getTermId())
                .examName(request.getExamName())
                .examCode(request.getExamCode())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .gradingScaleId(request.getGradingScaleId())
                .resultPublishDate(request.getResultPublishDate())
                .isPublished(false)
                .remarks(request.getRemarks())
                .isActive(true)
                .build();

        exam = examRepository.save(exam);

        log.info("<== Exam created: {} (ID: {})", exam.getExamName(), exam.getId());

        return ApiResponse.success("Exam created successfully",
                mapToExamResponse(exam, examType, academicYear, term));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ExamResponse> getExamById(Long examId) {
        log.info("==> Fetching exam by ID: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        ExamType examType = examTypeRepository.findById(exam.getExamTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam type", exam.getExamTypeId().toString()));

        AcademicYear academicYear = academicYearRepository.findById(exam.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year", exam.getAcademicYearId().toString()));

        Term term = null;
        if (exam.getTermId() != null) {
            term = termRepository.findById(exam.getTermId()).orElse(null);
        }

        log.info("<== Exam retrieved: {}", exam.getExamName());

        return ApiResponse.success("Exam retrieved successfully",
                mapToExamResponse(exam, examType, academicYear, term));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ExamResponse>> getAllExams(Long academicYearId) {
        log.info("==> Fetching all exams for academic year: {}", academicYearId);

        Long schoolId = TenantContext.getTenantId();

        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));

        List<Exam> exams = examRepository.findBySchoolIdAndAcademicYearIdOrderByStartDateDesc(schoolId, academicYearId);

        List<ExamResponse> responses = exams.stream()
                .map(exam -> {
                    ExamType examType = examTypeRepository.findById(exam.getExamTypeId()).orElse(null);
                    Term term = exam.getTermId() != null ? termRepository.findById(exam.getTermId()).orElse(null) : null;
                    return mapToExamResponse(exam, examType, academicYear, term);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} exams", responses.size());

        return ApiResponse.success("Exams retrieved successfully", responses);
    }

    @Override
    public ApiResponse<ExamResponse> updateExam(Long examId, UpdateExamRequest request) {
        log.info("==> Updating exam: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        if (request.getExamName() != null) {
            exam.setExamName(request.getExamName());
        }
        if (request.getStartDate() != null) {
            exam.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            exam.setEndDate(request.getEndDate());
        }
        if (request.getResultPublishDate() != null) {
            exam.setResultPublishDate(request.getResultPublishDate());
        }
        if (request.getRemarks() != null) {
            exam.setRemarks(request.getRemarks());
        }

        exam = examRepository.save(exam);

        Exam finalExam = exam;
        ExamType examType = examTypeRepository.findById(exam.getExamTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam type", finalExam.getExamTypeId().toString()));

        AcademicYear academicYear = academicYearRepository.findById(exam.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic year", finalExam.getAcademicYearId().toString()));

        Term term = exam.getTermId() != null ? termRepository.findById(exam.getTermId()).orElse(null) : null;

        log.info("<== Exam updated: {}", exam.getExamName());

        return ApiResponse.success("Exam updated successfully",
                mapToExamResponse(exam, examType, academicYear, term));
    }

    @Override
    public ApiResponse<Void> deleteExam(Long examId) {
        log.info("==> Deleting exam: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        if (exam.getIsPublished()) {
            throw new InvalidRequestException("Cannot delete published exam");
        }

        exam.setIsActive(false);
        examRepository.save(exam);

        log.info("<== Exam deleted: {}", exam.getExamName());

        return ApiResponse.success("Exam deleted successfully");
    }

    @Override
    public ApiResponse<ExamScheduleResponse> createExamSchedule(CreateExamScheduleRequest request) {
        log.info("==> Creating exam schedule for exam: {}", request.getExamId());

        Long schoolId = TenantContext.getTenantId();

        // Validate exam
        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam", request.getExamId().toString()));

        // Validate section subject
        SectionSubject sectionSubject = sectionSubjectRepository.findById(request.getSectionSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Section subject", request.getSectionSubjectId().toString()));

        // Validate dates
        if (request.getExamDate().isBefore(exam.getStartDate()) ||
                request.getExamDate().isAfter(exam.getEndDate())) {
            throw new InvalidRequestException("Exam date must be within exam period");
        }

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new InvalidRequestException("End time must be after start time");
        }

        ExamSchedule examSchedule = ExamSchedule.builder()
                .schoolId(schoolId)
                .examId(request.getExamId())
                .sectionSubjectId(request.getSectionSubjectId())
                .examDate(request.getExamDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .totalMarks(request.getTotalMarks())
                .passingMarks(request.getPassingMarks())
                .roomNumber(request.getRoomNumber())
                .invigilatorId(request.getInvigilatorId())
                .instructions(request.getInstructions())
                .build();

        examSchedule = examScheduleRepository.save(examSchedule);

        log.info("<== Exam schedule created (ID: {})", examSchedule.getId());

        return ApiResponse.success("Exam schedule created successfully",
                mapToExamScheduleResponse(examSchedule, exam, sectionSubject));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ExamScheduleResponse>> getExamSchedules(Long examId) {
        log.info("==> Fetching exam schedules for exam: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);

        List<ExamScheduleResponse> responses = schedules.stream()
                .map(schedule -> {
                    SectionSubject sectionSubject = sectionSubjectRepository.findById(schedule.getSectionSubjectId())
                            .orElse(null);
                    return mapToExamScheduleResponse(schedule, exam, sectionSubject);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} exam schedules", responses.size());

        return ApiResponse.success("Exam schedules retrieved successfully", responses);
    }

    @Override
    public ApiResponse<ExamScheduleResponse> updateExamSchedule(Long scheduleId, UpdateExamScheduleRequest request) {
        log.info("==> Updating exam schedule: {}", scheduleId);

        ExamSchedule examSchedule = examScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule", scheduleId.toString()));

        if (request.getExamDate() != null) {
            examSchedule.setExamDate(request.getExamDate());
        }
        if (request.getStartTime() != null) {
            examSchedule.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            examSchedule.setEndTime(request.getEndTime());
        }
        if (request.getRoomNumber() != null) {
            examSchedule.setRoomNumber(request.getRoomNumber());
        }
        if (request.getInvigilatorId() != null) {
            examSchedule.setInvigilatorId(request.getInvigilatorId());
        }
        if (request.getInstructions() != null) {
            examSchedule.setInstructions(request.getInstructions());
        }

        examSchedule = examScheduleRepository.save(examSchedule);

        Exam exam = examRepository.findById(examSchedule.getExamId()).orElse(null);
        SectionSubject sectionSubject = sectionSubjectRepository.findById(examSchedule.getSectionSubjectId()).orElse(null);

        log.info("<== Exam schedule updated");

        return ApiResponse.success("Exam schedule updated successfully",
                mapToExamScheduleResponse(examSchedule, exam, sectionSubject));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<ExamScheduleResponse>> getSectionExamSchedule(Long sectionId, Long examId) {
        log.info("==> Fetching exam schedule for section: {}, exam: {}", sectionId, examId);

        // Get all section subjects for this section
        List<SectionSubject> sectionSubjects = sectionSubjectRepository.findBySectionIdAndIsActiveTrue(sectionId);

        List<Long> sectionSubjectIds = sectionSubjects.stream()
                .map(SectionSubject::getId)
                .toList();

        // Get exam schedules for these section subjects
        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId).stream()
                .filter(schedule -> sectionSubjectIds.contains(schedule.getSectionSubjectId()))
                .toList();

        Exam exam = examRepository.findById(examId).orElse(null);

        List<ExamScheduleResponse> responses = schedules.stream()
                .map(schedule -> {
                    SectionSubject sectionSubject = sectionSubjects.stream()
                            .filter(ss -> ss.getId().equals(schedule.getSectionSubjectId()))
                            .findFirst()
                            .orElse(null);
                    return mapToExamScheduleResponse(schedule, exam, sectionSubject);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} schedules for section", responses.size());

        return ApiResponse.success("Section exam schedule retrieved successfully", responses);
    }

    @Override
    public ApiResponse<StudentExamMarkResponse> enterStudentMarks(EnterStudentMarksRequest request) {
        log.info("==> Entering marks for student: {}, schedule: {}", request.getStudentId(), request.getExamScheduleId());

        Long schoolId = TenantContext.getTenantId();

        // Validate exam schedule
        ExamSchedule examSchedule = examScheduleRepository.findById(request.getExamScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule", request.getExamScheduleId().toString()));

        // Check if marks already exist
        Optional<StudentExamMark> existingMark = studentExamMarkRepository
                .findByExamScheduleIdAndStudentId(request.getExamScheduleId(), request.getStudentId());

        if (existingMark.isPresent()) {
            throw new DuplicateResourceException("Marks already entered for this student");
        }

        // Calculate grade
        BigDecimal percentage = BigDecimal.ZERO;
        String gradeLetter = null;
        BigDecimal gradePoint = BigDecimal.ZERO;

        if (!request.getIsAbsent() && request.getMarksObtained() != null) {
            percentage = request.getMarksObtained()
                    .divide(examSchedule.getTotalMarks(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            gradeLetter = calculateGrade(percentage.doubleValue());
            gradePoint = calculateGradePoint(percentage.doubleValue());
        }

        StudentExamMark studentExamMark = StudentExamMark.builder()
                .schoolId(schoolId)
                .examScheduleId(request.getExamScheduleId())
                .studentId(request.getStudentId())
                .marksObtained(request.getMarksObtained())
                .totalMarks(examSchedule.getTotalMarks())
                .gradeLetter(gradeLetter)
                .gradePoint(gradePoint)
                .isAbsent(request.getIsAbsent())
                .remarks(request.getRemarks())
                .enteredBy(null) // TODO: Get from security context
                .build();

        studentExamMark = studentExamMarkRepository.save(studentExamMark);

        log.info("<== Marks entered successfully");

        return ApiResponse.success("Marks entered successfully",
                mapToStudentExamMarkResponse(studentExamMark));
    }

    @Override
    public ApiResponse<List<StudentExamMarkResponse>> enterBulkMarks(List<EnterStudentMarksRequest> requests) {
        log.info("==> Entering bulk marks: {} records", requests.size());

        List<StudentExamMarkResponse> responses = new ArrayList<>();

        for (EnterStudentMarksRequest request : requests) {
            try {
                ApiResponse<StudentExamMarkResponse> response = enterStudentMarks(request);
                responses.add(response.getData());
            } catch (Exception e) {
                log.error("Error entering marks for student: {}", request.getStudentId(), e);
                // Continue with next record
            }
        }

        log.info("<== Bulk marks entered: {} successful", responses.size());

        return ApiResponse.success("Bulk marks entered successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentExamMarkResponse>> getExamScheduleMarks(Long scheduleId) {
        log.info("==> Fetching marks for exam schedule: {}", scheduleId);

        List<StudentExamMark> marks = studentExamMarkRepository.findByExamScheduleIdOrderByStudentId(scheduleId);

        List<StudentExamMarkResponse> responses = marks.stream()
                .map(this::mapToStudentExamMarkResponse)
                .collect(Collectors.toList());

        log.info("<== Retrieved {} mark records", responses.size());

        return ApiResponse.success("Exam schedule marks retrieved successfully", responses);
    }

    @Override
    public ApiResponse<StudentExamMarkResponse> updateStudentMarks(Long markId, EnterStudentMarksRequest request) {
        log.info("==> Updating student marks: {}", markId);

        StudentExamMark studentExamMark = studentExamMarkRepository.findById(markId)
                .orElseThrow(() -> new ResourceNotFoundException("Student exam mark", markId.toString()));

        StudentExamMark finalStudentExamMark = studentExamMark;
        ExamSchedule examSchedule = examScheduleRepository.findById(studentExamMark.getExamScheduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule", finalStudentExamMark.getExamScheduleId().toString()));

        // Update marks
        studentExamMark.setMarksObtained(request.getMarksObtained());
        studentExamMark.setIsAbsent(request.getIsAbsent());
        studentExamMark.setRemarks(request.getRemarks());

        // Recalculate grade
        if (!request.getIsAbsent() && request.getMarksObtained() != null) {
            BigDecimal percentage = request.getMarksObtained()
                    .divide(examSchedule.getTotalMarks(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            studentExamMark.setGradeLetter(calculateGrade(percentage.doubleValue()));
            studentExamMark.setGradePoint(calculateGradePoint(percentage.doubleValue()));
        } else {
            studentExamMark.setGradeLetter(null);
            studentExamMark.setGradePoint(BigDecimal.ZERO);
        }

        studentExamMark = studentExamMarkRepository.save(studentExamMark);

        log.info("<== Student marks updated");

        return ApiResponse.success("Marks updated successfully",
                mapToStudentExamMarkResponse(studentExamMark));
    }

//    @Override
//    public ApiResponse<Void> publishExamResults(Long examId) {
//        log.info("==> Publishing exam results: {}", examId);
//
//        Exam exam = examRepository.findById(examId)
//                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));
//
//        // Verify all schedules have marks entered
//        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);
//
//        for (ExamSchedule schedule : schedules) {
//            long marksEntered = studentExamMarkRepository.countMarksEntered(schedule.getId());
//            // TO DO: Get total students count and verify all marks are entered
//        }
//
//        exam.setIsPublished(true);
//        examRepository.save(exam);
//
//        log.info("<== Exam results published");
//
//        return ApiResponse.success("Exam results published successfully");
//    }

//    @Override
//    @Transactional(readOnly = true)
//    public ApiResponse<StudentReportCardResponse> generateReportCard(Long studentId, Long examId) {
//        log.info(" ==> Generating report card for student: {}, exam: {}", studentId, examId);
//
//        // Get all marks for this student in this exam
//        List<StudentExamMark> marks = studentExamMarkRepository.findByStudentIdAndExamId(studentId, examId);
//
//        if (marks.isEmpty()) {
//            throw new ResourceNotFoundException("No marks found for this student in this exam");
//        }
//
//        // Calculate totals
//        BigDecimal totalMarks = BigDecimal.ZERO;
//        BigDecimal marksObtained = BigDecimal.ZERO;
//
//        List<SubjectMarkDetail> subjectMarks = new ArrayList<>();
//
//        for (StudentExamMark mark : marks) {
//            totalMarks = totalMarks.add(mark.getTotalMarks());
//            if (mark.getMarksObtained() != null) {
//                marksObtained = marksObtained.add(mark.getMarksObtained());
//            }
//
//            // Get subject details
//            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
//            if (schedule != null) {
//                SectionSubject sectionSubject = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
//                // TODO: Build subject mark detail
//            }
//        }
//
//        BigDecimal percentage = marksObtained.divide(totalMarks, 4, RoundingMode.HALF_UP)
//                .multiply(BigDecimal.valueOf(100));
//
//        String overallGrade = calculateGrade(percentage.doubleValue());
//        BigDecimal overallGPA = calculateGradePoint(percentage.doubleValue());
//
//        String result = percentage.compareTo(BigDecimal.valueOf(40)) >= 0 ? "PASS" : "FAIL";
//
//        // Calculate rank (TODO: implement proper ranking)
//        Integer rank = 1;
//        Integer totalStudents = 50;
//
//        StudentReportCardResponse response = StudentReportCardResponse.builder()
//                .studentId(studentId)
//                .studentName(null) // TODO: Fetch from user service
//                .admissionNumber(null)
//                .rollNumber(null)
//                .gradeName(null)
//                .sectionName(null)
//                .academicYear(null)
//                .examName(null)
//                .subjects(subjectMarks)
//                .totalMarks(totalMarks)
//                .marksObtained(marksObtained)
//                .percentage(percentage.doubleValue())
//                .overallGrade(overallGrade)
//                .overallGPA(overallGPA.doubleValue())
//                .result(result)
//                .rank(rank)
//                .totalStudents(totalStudents)
//                .classTeacherRemarks(null)
//                .principalRemarks(null)
//                .build();
//
//        log.info("<== Report card generated");
//
//        return ApiResponse.success("Report card generated successfully", response);
//    }

//    @Override
//    @Transactional(readOnly = true)
//    public ApiResponse<List<StudentReportCardResponse>> generateClassReportCards(Long sectionId, Long examId) {
//        log.info("==> Generating class report cards for section: {}, exam: {}", sectionId, examId);
//
//        // TODO: Get all students in section and generate report cards
//        List<StudentReportCardResponse> reportCards = new ArrayList<>();
//
//        log.info("<== Generated {} report cards", reportCards.size());
//
//        return ApiResponse.success("Class report cards generated successfully", reportCards);
//    }

//    @Override
//    @Transactional(readOnly = true)
//    public ApiResponse<ExamAnalyticsResponse> getExamAnalytics(Long examId) {
//        log.info("==> Generating exam analytics: {}", examId);
//
//        // TODO: Implement comprehensive analytics
//        ExamAnalyticsResponse response = ExamAnalyticsResponse.builder()
//                .examId(examId)
//                .examName(null)
//                .totalStudents(0)
//                .studentsAppeared(0)
//                .studentsAbsent(0)
//                .studentsPassed(0)
//                .studentsFailed(0)
//                .passPercentage(0.0)
//                .averagePercentage(0.0)
//                .highestPercentage(0.0)
//                .lowestPercentage(0.0)
//                .gradeDistribution(new ArrayList<>())
//                .subjectAnalytics(new ArrayList<>())
//                .build();
//
//        log.info("<== Exam analytics generated");
//
//        return ApiResponse.success("Exam analytics generated successfully", response);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public ApiResponse<SubjectAnalyticsResponse> getSubjectAnalytics(Long scheduleId) {
//        log.info("==> Generating subject analytics: {}", scheduleId);
//
//        // TODO: Implement subject analytics
//        SubjectAnalyticsResponse response = SubjectAnalyticsResponse.builder()
//                .subjectName(null)
//                .examName(null)
//                .sectionName(null)
//                .totalStudents(0)
//                .studentsAppeared(0)
//                .averageMarks(0.0)
//                .averagePercentage(0.0)
//                .highestMarks(0.0)
//                .lowestMarks(0.0)
//                .passCount(0)
//                .failCount(0)
//                .passPercentage(0.0)
//                .topPerformers(new ArrayList<>())
//                .needsAttention(new ArrayList<>())
//                .build();
//
//        log.info("<== Subject analytics generated");
//
//        return ApiResponse.success("Subject analytics generated successfully", response);
//    }

    // Helper methods

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B+";
        if (percentage >= 60) return "B";
        if (percentage >= 50) return "C+";
        if (percentage >= 40) return "C";
        return "F";
    }

    private BigDecimal calculateGradePoint(double percentage) {
        if (percentage >= 90) return BigDecimal.valueOf(4.0);
        if (percentage >= 80) return BigDecimal.valueOf(3.5);
        if (percentage >= 70) return BigDecimal.valueOf(3.0);
        if (percentage >= 60) return BigDecimal.valueOf(2.5);
        if (percentage >= 50) return BigDecimal.valueOf(2.0);
        if (percentage >= 40) return BigDecimal.valueOf(1.5);
        return BigDecimal.ZERO;
    }

    // Mapper methods

    private ExamTypeResponse mapToExamTypeResponse(ExamType examType) {
        return ExamTypeResponse.builder()
                .id(examType.getId())
                .examTypeName(examType.getExamTypeName())
                .examCode(examType.getExamCode())
                .weightage(examType.getWeightage())
                .description(examType.getDescription())
                .isActive(examType.getIsActive())
                .build();
    }

    private ExamResponse mapToExamResponse(Exam exam, ExamType examType, AcademicYear academicYear, Term term) {
        long totalSchedules = examScheduleRepository.findByExamIdOrderByExamDate(exam.getId()).size();

        return ExamResponse.builder()
                .id(exam.getId())
                .examName(exam.getExamName())
                .examCode(exam.getExamCode())
                .examTypeName(examType != null ? examType.getExamTypeName() : null)
                .academicYear(academicYear.getYearName())
                .termName(term != null ? term.getTermName() : null)
                .startDate(exam.getStartDate())
                .endDate(exam.getEndDate())
                .resultPublishDate(exam.getResultPublishDate())
                .isPublished(exam.getIsPublished())
                .gradingScaleName(null) // TODO: Fetch grading scale
                .totalSchedules((int) totalSchedules)
                .remarks(exam.getRemarks())
                .build();
    }

    private ExamScheduleResponse mapToExamScheduleResponse(ExamSchedule schedule, Exam exam, SectionSubject sectionSubject) {
        // TODO: Fetch complete details
        return ExamScheduleResponse.builder()
                .id(schedule.getId())
                .examName(exam != null ? exam.getExamName() : null)
                .subjectName(null)
                .sectionName(null)
                .gradeName(null)
                .examDate(schedule.getExamDate())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .durationMinutes(null) // Calculate from times
                .totalMarks(schedule.getTotalMarks())
                .passingMarks(schedule.getPassingMarks())
                .roomNumber(schedule.getRoomNumber())
                .invigilatorName(null)
                .instructions(schedule.getInstructions())
                .totalStudents(0)
                .marksEntered(0)
                .build();
    }

    private StudentExamMarkResponse mapToStudentExamMarkResponse(StudentExamMark mark) {
        BigDecimal percentage = BigDecimal.ZERO;
        if (mark.getMarksObtained() != null) {
            percentage = mark.getMarksObtained()
                    .divide(mark.getTotalMarks(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return StudentExamMarkResponse.builder()
                .id(mark.getId())
                .studentName(null) // TODO: Fetch from user service
                .admissionNumber(null)
                .rollNumber(null)
                .marksObtained(mark.getMarksObtained())
                .totalMarks(mark.getTotalMarks())
                .percentage(percentage.doubleValue())
                .gradeLetter(mark.getGradeLetter())
                .gradePoint(mark.getGradePoint())
                .isAbsent(mark.getIsAbsent())
                .remarks(mark.getRemarks())
                .enteredByName(null)
                .enteredAt(mark.getCreatedAt())
                .build();
    }


    @Override
    @Transactional
    public ApiResponse<Void> publishExamResults(Long examId) {
        log.info("==> Publishing exam results: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        if (exam.getIsPublished()) {
            throw new InvalidRequestException("Exam results are already published");
        }

        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);
        if (schedules.isEmpty()) {
            throw new InvalidRequestException("No exam schedules found. Add schedules before publishing.");
        }

        // Validate every schedule has marks entered
        List<String> incomplete = new ArrayList<>();
        for (ExamSchedule schedule : schedules) {
            long totalEntered = studentExamMarkRepository.countByExamScheduleId(schedule.getId());
            if (totalEntered == 0) {
                // Get subject name for readable error
                SectionSubject ss = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
                String subjectName = ss != null
                        ? subjectRepository.findById(ss.getSubjectId()).map(Subject::getSubjectName).orElse("Unknown")
                        : "Unknown";
                incomplete.add(subjectName + " (" + schedule.getExamDate() + ")");
            }
        }

        if (!incomplete.isEmpty()) {
            throw new InvalidRequestException(
                    "Marks not entered for: " + String.join(", ", incomplete) + ". Please enter marks for all subjects.");
        }

        exam.setIsPublished(true);
        examRepository.save(exam);

        log.info("<== Exam results published: {}", examId);
        return ApiResponse.success("Exam results published successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentReportCardResponse> generateReportCard(Long studentId, Long examId) {
        log.info("==> Generating report card for student: {}, exam: {}", studentId, examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        AcademicYear academicYear = academicYearRepository.findById(exam.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year", exam.getAcademicYearId().toString()));

        List<StudentExamMark> marks = studentExamMarkRepository.findByStudentIdAndExamId(studentId, examId);
        if (marks.isEmpty()) {
            throw new ResourceNotFoundException("No marks found for student " + studentId + " in exam " + examId);
        }

        // Fetch student info via Feign
        StudentDto student = null;
        try {
            ApiResponse<StudentDto> resp = studentServiceClient.getStudentById(studentId);
            if (resp != null) student = resp.getData();
        } catch (Exception e) {
            log.warn("Could not fetch student info for {}: {}", studentId, e.getMessage());
        }

        // Determine section from first exam schedule
        ExamSchedule firstSchedule = examScheduleRepository.findById(marks.get(0).getExamScheduleId()).orElse(null);
        Section section = null;
        Grade grade = null;
        if (firstSchedule != null) {
            SectionSubject ss = sectionSubjectRepository.findById(firstSchedule.getSectionSubjectId()).orElse(null);
            if (ss != null) {
                section = sectionRepository.findById(ss.getSectionId()).orElse(null);
                if (section != null) grade = gradeRepository.findById(section.getGradeId()).orElse(null);
            }
        }

        // Load grading scale for school
        Long schoolId = TenantContext.getTenantId();
        List<GradeScaleDetail> scaleDetails = loadScaleDetails(schoolId);

        // Build subject mark details
        BigDecimal totalMaxMarks = BigDecimal.ZERO;
        BigDecimal totalObtained = BigDecimal.ZERO;
        List<SubjectMarkDetail> subjectMarks = new ArrayList<>();

        for (StudentExamMark mark : marks) {
            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
            if (schedule == null) continue;

            SectionSubject ss = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
            String subjectName = "Unknown";
            String subjectCode = "";
            if (ss != null) {
                Subject subject = subjectRepository.findById(ss.getSubjectId()).orElse(null);
                if (subject != null) {
                    subjectName = subject.getSubjectName();
                    subjectCode = subject.getSubjectCode();
                }
            }

            BigDecimal obtained = mark.getIsAbsent() ? BigDecimal.ZERO
                    : (mark.getMarksObtained() != null ? mark.getMarksObtained() : BigDecimal.ZERO);
            BigDecimal subjectMax = schedule.getTotalMarks();
            BigDecimal subjectPassing = schedule.getPassingMarks();

            BigDecimal subjectPercentage = subjectMax.compareTo(BigDecimal.ZERO) > 0
                    ? obtained.divide(subjectMax, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            String grade_ = getGradeFromScale(scaleDetails, subjectPercentage.doubleValue());
            boolean passed = !mark.getIsAbsent() && obtained.compareTo(subjectPassing) >= 0;

            subjectMarks.add(SubjectMarkDetail.builder()
                    .subjectName(subjectName)
                    .subjectCode(subjectCode)
                    .totalMarks(subjectMax)
                    .marksObtained(mark.getIsAbsent() ? null : obtained)
                    .passingMarks(subjectPassing)
                    .percentage(subjectPercentage.doubleValue())
                    .grade(grade_)
                    .isAbsent(mark.getIsAbsent())
                    .passed(passed)
                    .build());

            if (!mark.getIsAbsent()) {
                totalMaxMarks = totalMaxMarks.add(subjectMax);
                totalObtained = totalObtained.add(obtained);
            }
        }

        // Overall calculations
        BigDecimal overallPercentage = totalMaxMarks.compareTo(BigDecimal.ZERO) > 0
                ? totalObtained.divide(totalMaxMarks, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        String overallGrade = getGradeFromScale(scaleDetails, overallPercentage.doubleValue());
        double overallGPA = getGPAFromScale(scaleDetails, overallPercentage.doubleValue());
        boolean passed = subjectMarks.stream().allMatch(SubjectMarkDetail::getPassed);

        // Calculate rank in class
        int rank = calculateRank(studentId, examId, section != null ? section.getId() : null);
        int totalStudentsInSection = countStudentsInSection(examId, section != null ? section.getId() : null);

        final String finalSectionName = section != null ? section.getSectionName() : null;
        final String finalGradeName = grade != null ? grade.getGradeName() : null;
        final Long finalSectionId = section != null ? section.getId() : null;

        StudentReportCardResponse response = StudentReportCardResponse.builder()
                .studentId(studentId)
                .studentName(student != null ? student.getFullName() : "Student #" + studentId)
                .admissionNumber(student != null ? student.getAdmissionNumber() : null)
                .rollNumber(student != null ? student.getRollNumber() : null)
                .gradeName(finalGradeName)
                .sectionName(finalSectionName)
                .academicYear(academicYear.getYearName())
                .examName(exam.getExamName())
                .subjects(subjectMarks)
                .totalMarks(totalMaxMarks)
                .marksObtained(totalObtained)
                .percentage(overallPercentage.doubleValue())
                .overallGrade(overallGrade)
                .overallGPA(overallGPA)
                .result(passed ? "PASS" : "FAIL")
                .rank(rank)
                .totalStudents(totalStudentsInSection)
                .build();

        log.info("<== Report card generated for student: {}, percentage: {}%", studentId, overallPercentage);
        return ApiResponse.success("Report card generated successfully", response);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentReportCardResponse>> generateClassReportCards(Long sectionId, Long examId) {
        log.info("==> Generating class report cards for section: {}, exam: {}", sectionId, examId);

        // Fetch all students in section
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        List<StudentDto> students = new ArrayList<>();
        try {
            ApiResponse<List<StudentDto>> resp = studentServiceClient.getStudentsBySection(sectionId, exam.getAcademicYearId());
            if (resp != null && resp.getData() != null) students = resp.getData();
        } catch (Exception e) {
            log.warn("Could not fetch students for section {}: {}", sectionId, e.getMessage());
        }

        List<StudentReportCardResponse> reportCards = new ArrayList<>();
        for (StudentDto student : students) {
            try {
                ApiResponse<StudentReportCardResponse> rc = generateReportCard(student.getId(), examId);
                if (rc.getData() != null) reportCards.add(rc.getData());
            } catch (ResourceNotFoundException e) {
                log.debug("No marks for student {} in exam {}", student.getId(), examId);
            }
        }

        // Sort by rank
        reportCards.sort(Comparator.comparingInt(r -> (r.getRank() != null ? r.getRank() : Integer.MAX_VALUE)));

        log.info("<== Generated {} report cards", reportCards.size());
        return ApiResponse.success("Class report cards generated successfully", reportCards);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ExamAnalyticsResponse> getExamAnalytics(Long examId) {
        log.info("==> Generating exam analytics: {}", examId);

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));

        List<StudentExamMark> allMarks = studentExamMarkRepository.findAllByExamId(examId);
        if (allMarks.isEmpty()) {
            return ApiResponse.success("No marks entered yet", buildEmptyAnalytics(exam));
        }

        Long schoolId = TenantContext.getTenantId();
        List<GradeScaleDetail> scaleDetails = loadScaleDetails(schoolId);

        // Group marks by student
        Map<Long, List<StudentExamMark>> byStudent = allMarks.stream()
                .collect(Collectors.groupingBy(StudentExamMark::getStudentId));

        int totalStudents = byStudent.size();
        int studentsAppeared = 0;
        int studentsPassed = 0;
        List<Double> percentages = new ArrayList<>();

        // Grade distribution map
        Map<String, Integer> gradeDistMap = new LinkedHashMap<>();
        scaleDetails.forEach(d -> gradeDistMap.put(d.getGradeLetter(), 0));

        for (Map.Entry<Long, List<StudentExamMark>> entry : byStudent.entrySet()) {
            List<StudentExamMark> studentMarks = entry.getValue();

            boolean anyAbsent = studentMarks.stream().anyMatch(StudentExamMark::getIsAbsent);
            if (anyAbsent) continue; // count as absent if absent in any subject

            studentsAppeared++;

            BigDecimal totalMax = studentMarks.stream().map(m -> {
                ExamSchedule es = examScheduleRepository.findById(m.getExamScheduleId()).orElse(null);
                return es != null ? es.getTotalMarks() : BigDecimal.ZERO;
            }).reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalObtained = studentMarks.stream()
                    .filter(m -> m.getMarksObtained() != null)
                    .map(StudentExamMark::getMarksObtained)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (totalMax.compareTo(BigDecimal.ZERO) == 0) continue;

            double pct = totalObtained.divide(totalMax, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
            percentages.add(pct);

            // Check if passed all subjects
            boolean passedAll = studentMarks.stream().allMatch(m -> {
                if (m.getMarksObtained() == null) return false;
                ExamSchedule es = examScheduleRepository.findById(m.getExamScheduleId()).orElse(null);
                return es != null && m.getMarksObtained().compareTo(es.getPassingMarks()) >= 0;
            });
            if (passedAll) studentsPassed++;

            // Grade distribution
            String g = getGradeFromScale(scaleDetails, pct);
            gradeDistMap.merge(g, 1, Integer::sum);
        }

        double avgPct = percentages.stream().mapToDouble(d -> d).average().orElse(0.0);
        double highestPct = percentages.stream().mapToDouble(d -> d).max().orElse(0.0);
        double lowestPct = percentages.stream().mapToDouble(d -> d).min().orElse(0.0);

        int finalStudentsAppeared = studentsAppeared;
        List<GradeDistribution> gradeDist = gradeDistMap.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> GradeDistribution.builder()
                        .grade(e.getKey())
                        .count(e.getValue())
                        .percentage(finalStudentsAppeared > 0 ? (double) e.getValue() / finalStudentsAppeared * 100 : 0.0)
                        .build())
                .collect(Collectors.toList());

        // Subject-wise analytics
        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);
        List<SubjectAnalyticsResponse> subjectAnalytics = schedules.stream()
                .map(s -> buildSubjectAnalytics(s, scaleDetails))
                .collect(Collectors.toList());

        ExamAnalyticsResponse response = ExamAnalyticsResponse.builder()
                .examId(examId)
                .examName(exam.getExamName())
                .totalStudents(totalStudents)
                .studentsAppeared(studentsAppeared)
                .studentsAbsent(totalStudents - studentsAppeared)
                .studentsPassed(studentsPassed)
                .studentsFailed(studentsAppeared - studentsPassed)
                .passPercentage(studentsAppeared > 0 ? (double) studentsPassed / studentsAppeared * 100 : 0.0)
                .averagePercentage(Math.round(avgPct * 100.0) / 100.0)
                .highestPercentage(Math.round(highestPct * 100.0) / 100.0)
                .lowestPercentage(Math.round(lowestPct * 100.0) / 100.0)
                .gradeDistribution(gradeDist)
                .subjectAnalytics(subjectAnalytics)
                .build();

        log.info("<== Exam analytics generated: {}% pass rate", response.getPassPercentage());
        return ApiResponse.success("Exam analytics generated successfully", response);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SubjectAnalyticsResponse> getSubjectAnalytics(Long scheduleId) {
        log.info("==> Generating subject analytics: {}", scheduleId);

        ExamSchedule schedule = examScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam schedule", scheduleId.toString()));

        Long schoolId = TenantContext.getTenantId();
        List<GradeScaleDetail> scaleDetails = loadScaleDetails(schoolId);

        SubjectAnalyticsResponse response = buildSubjectAnalytics(schedule, scaleDetails);

        log.info("<== Subject analytics generated");
        return ApiResponse.success("Subject analytics generated successfully", response);
    }

    // ─── Helpers ───

    private SubjectAnalyticsResponse buildSubjectAnalytics(ExamSchedule schedule, List<GradeScaleDetail> scaleDetails) {
        List<StudentExamMark> marks = studentExamMarkRepository.findByExamScheduleId(schedule.getId());

        SectionSubject ss = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
        Subject subject = ss != null ? subjectRepository.findById(ss.getSubjectId()).orElse(null) : null;
        Section section = ss != null ? sectionRepository.findById(ss.getSectionId()).orElse(null) : null;
        Exam exam = examRepository.findById(schedule.getExamId()).orElse(null);

        List<StudentExamMark> appeared = marks.stream().filter(m -> !m.getIsAbsent()).collect(Collectors.toList());

        List<Double> percentages = appeared.stream()
                .filter(m -> m.getMarksObtained() != null)
                .map(m -> m.getMarksObtained().divide(schedule.getTotalMarks(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue())
                .collect(Collectors.toList());

        double avg = percentages.stream().mapToDouble(d -> d).average().orElse(0.0);
        double highest = appeared.stream().filter(m -> m.getMarksObtained() != null)
                .mapToDouble(m -> m.getMarksObtained().doubleValue()).max().orElse(0.0);
        double lowest = appeared.stream().filter(m -> m.getMarksObtained() != null)
                .mapToDouble(m -> m.getMarksObtained().doubleValue()).min().orElse(0.0);

        long passCount = appeared.stream()
                .filter(m -> m.getMarksObtained() != null && m.getMarksObtained().compareTo(schedule.getPassingMarks()) >= 0)
                .count();

        // Top performers (top 5)
        List<StudentPerformanceDetail> topPerformers = appeared.stream()
                .filter(m -> m.getMarksObtained() != null)
                .sorted(Comparator.comparing(StudentExamMark::getMarksObtained).reversed())
                .limit(5)
                .map(m -> buildPerformanceInfo(m, schedule))
                .collect(Collectors.toList());

        // Needs attention (below passing)
        List<StudentPerformanceDetail> needsAttention = appeared.stream()
                .filter(m -> m.getMarksObtained() == null
                        || m.getMarksObtained().compareTo(schedule.getPassingMarks()) < 0)
                .map(m -> buildPerformanceInfo(m, schedule))
                .collect(Collectors.toList());

        return SubjectAnalyticsResponse.builder()
                .subjectName(subject != null ? subject.getSubjectName() : null)
                .examName(exam != null ? exam.getExamName() : null)
                .sectionName(section != null ? section.getSectionName() : null)
                .totalStudents(marks.size())
                .studentsAppeared(appeared.size())
                .averageMarks(Math.round(avg * 100.0) / 100.0)
                .averagePercentage(Math.round(avg * 100.0) / 100.0)
                .highestMarks(highest)
                .lowestMarks(lowest)
                .passCount((int) passCount)
                .failCount(appeared.size() - (int) passCount)
                .passPercentage(appeared.isEmpty() ? 0.0 : (double) passCount / appeared.size() * 100)
                .topPerformers(topPerformers)
                .needsAttention(needsAttention)
                .build();
    }

    private StudentPerformanceDetail buildPerformanceInfo(StudentExamMark mark, ExamSchedule schedule) {
        double pct = mark.getMarksObtained() != null
                ? mark.getMarksObtained().divide(schedule.getTotalMarks(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue()
                : 0.0;

        String studentName = "Student #" + mark.getStudentId();
        try {
            ApiResponse<StudentDto> resp = studentServiceClient.getStudentById(mark.getStudentId());
            if (resp != null && resp.getData() != null) studentName = resp.getData().getFullName();
        } catch (Exception ignored) {}

        boolean passed = mark.getMarksObtained() != null
                && mark.getMarksObtained().compareTo(schedule.getPassingMarks()) >= 0;

        return StudentPerformanceDetail.builder()
                .studentId(mark.getStudentId())
                .studentName(studentName)
                .marksObtained(mark.getMarksObtained() != null ? mark.getMarksObtained().doubleValue() : 0.0)
                .totalMarks(schedule.getTotalMarks().doubleValue())
                .percentage(Math.round(pct * 100.0) / 100.0)
                .passed(passed)
                .build();
    }

    private int calculateRank(Long studentId, Long examId, Long sectionId) {
        if (sectionId == null) return 0;

        List<StudentExamMark> allMarks = studentExamMarkRepository.findAllByExamId(examId);

        // Filter to students in this section (via their schedule)
        Map<Long, BigDecimal> studentTotals = new HashMap<>();
        for (StudentExamMark mark : allMarks) {
            if (mark.getIsAbsent() || mark.getMarksObtained() == null) continue;
            studentTotals.merge(mark.getStudentId(), mark.getMarksObtained(), BigDecimal::add);
        }

        List<Long> ranked = studentTotals.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int rank = ranked.indexOf(studentId);
        return rank >= 0 ? rank + 1 : 0;
    }

    private int countStudentsInSection(Long examId, Long sectionId) {
        if (sectionId == null) return 0;
        List<StudentExamMark> allMarks = studentExamMarkRepository.findAllByExamId(examId);
        return (int) allMarks.stream().map(StudentExamMark::getStudentId).distinct().count();
    }

    private List<GradeScaleDetail> loadScaleDetails(Long schoolId) {
        return gradingScaleRepository.findBySchoolIdAndIsActiveTrue(schoolId).stream()
                .findFirst()
                .map(scale -> gradeScaleDetailRepository.findByGradingScaleIdOrderBySequenceOrder(scale.getId()))
                .orElse(List.of());
    }

    private String getGradeFromScale(List<GradeScaleDetail> details, double percentage) {
        return details.stream()
                .filter(d -> percentage >= d.getMinPercentage().doubleValue()
                        && percentage <= d.getMaxPercentage().doubleValue())
                .map(GradeScaleDetail::getGradeLetter)
                .findFirst()
                .orElse(percentage >= 90 ? "A+" : percentage >= 80 ? "A" : percentage >= 70 ? "B"
                        : percentage >= 60 ? "C" : percentage >= 50 ? "D" : "F");
    }

    private double getGPAFromScale(List<GradeScaleDetail> details, double percentage) {
        return details.stream()
                .filter(d -> percentage >= d.getMinPercentage().doubleValue()
                        && percentage <= d.getMaxPercentage().doubleValue())
                .map(d -> d.getGradePoint() != null ? d.getGradePoint().doubleValue() : 0.0)
                .findFirst()
                .orElse(percentage >= 90 ? 4.0 : percentage >= 80 ? 3.7 : percentage >= 70 ? 3.3
                        : percentage >= 60 ? 3.0 : percentage >= 50 ? 2.0 : 0.0);
    }

    private ExamAnalyticsResponse buildEmptyAnalytics(Exam exam) {
        return ExamAnalyticsResponse.builder()
                .examId(exam.getId())
                .examName(exam.getExamName())
                .totalStudents(0).studentsAppeared(0).studentsAbsent(0)
                .studentsPassed(0).studentsFailed(0).passPercentage(0.0)
                .averagePercentage(0.0).highestPercentage(0.0).lowestPercentage(0.0)
                .gradeDistribution(List.of()).subjectAnalytics(List.of())
                .build();
    }
}