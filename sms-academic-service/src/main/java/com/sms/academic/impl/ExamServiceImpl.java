package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.model.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.ExamService;
import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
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
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final GradingScaleRepository gradingScaleRepository;
    private final SectionRepository sectionRepository;
    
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
        
        ExamType examType = examTypeRepository.findById(exam.getExamTypeId())
            .orElseThrow(() -> new ResourceNotFoundException("Exam type", exam.getExamTypeId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(exam.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", exam.getAcademicYearId().toString()));
        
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
            .collect(Collectors.toList());
        
        // Get exam schedules for these section subjects
        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId).stream()
            .filter(schedule -> sectionSubjectIds.contains(schedule.getSectionSubjectId()))
            .collect(Collectors.toList());
        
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
        
        ExamSchedule examSchedule = examScheduleRepository.findById(studentExamMark.getExamScheduleId())
            .orElseThrow(() -> new ResourceNotFoundException("Exam schedule", studentExamMark.getExamScheduleId().toString()));
        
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
    
    @Override
    public ApiResponse<Void> publishExamResults(Long examId) {
        log.info("==> Publishing exam results: {}", examId);
        
        Exam exam = examRepository.findById(examId)
            .orElseThrow(() -> new ResourceNotFoundException("Exam", examId.toString()));
        
        // Verify all schedules have marks entered
        List<ExamSchedule> schedules = examScheduleRepository.findByExamIdOrderByExamDate(examId);
        
        for (ExamSchedule schedule : schedules) {
            long marksEntered = studentExamMarkRepository.countMarksEntered(schedule.getId());
            // TODO: Get total students count and verify all marks are entered
        }
        
        exam.setIsPublished(true);
        examRepository.save(exam);
        
        log.info("<== Exam results published");
        
        return ApiResponse.success("Exam results published successfully");
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentReportCardResponse> generateReportCard(Long studentId, Long examId) {
        log.info("==> Generating report card for student: {}, exam: {}", studentId, examId);
        
        // Get all marks for this student in this exam
        List<StudentExamMark> marks = studentExamMarkRepository.findByStudentIdAndExamId(studentId, examId);
        
        if (marks.isEmpty()) {
            throw new ResourceNotFoundException("No marks found for this student in this exam");
        }
        
        // Calculate totals
        BigDecimal totalMarks = BigDecimal.ZERO;
        BigDecimal marksObtained = BigDecimal.ZERO;
        
        List<SubjectMarkDetail> subjectMarks = new ArrayList<>();
        
        for (StudentExamMark mark : marks) {
            totalMarks = totalMarks.add(mark.getTotalMarks());
            if (mark.getMarksObtained() != null) {
                marksObtained = marksObtained.add(mark.getMarksObtained());
            }
            
            // Get subject details
            ExamSchedule schedule = examScheduleRepository.findById(mark.getExamScheduleId()).orElse(null);
            if (schedule != null) {
                SectionSubject sectionSubject = sectionSubjectRepository.findById(schedule.getSectionSubjectId()).orElse(null);
                // TODO: Build subject mark detail
            }
        }
        
        BigDecimal percentage = marksObtained.divide(totalMarks, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        String overallGrade = calculateGrade(percentage.doubleValue());
        BigDecimal overallGPA = calculateGradePoint(percentage.doubleValue());
        
        String result = percentage.compareTo(BigDecimal.valueOf(40)) >= 0 ? "PASS" : "FAIL";
        
        // Calculate rank (TODO: implement proper ranking)
        Integer rank = 1;
        Integer totalStudents = 50;
        
        StudentReportCardResponse response = StudentReportCardResponse.builder()
            .studentId(studentId)
            .studentName(null) // TODO: Fetch from user service
            .admissionNumber(null)
            .rollNumber(null)
            .gradeName(null)
            .sectionName(null)
            .academicYear(null)
            .examName(null)
            .subjects(subjectMarks)
            .totalMarks(totalMarks.intValue())
            .marksObtained(marksObtained.intValue())
            .percentage(percentage.doubleValue())
            .overallGrade(overallGrade)
            .overallGPA(overallGPA.doubleValue())
            .result(result)
            .rank(rank)
            .totalStudents(totalStudents)
            .classTeacherRemarks(null)
            .principalRemarks(null)
            .build();
        
        log.info("<== Report card generated");
        
        return ApiResponse.success("Report card generated successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentReportCardResponse>> generateClassReportCards(Long sectionId, Long examId) {
        log.info("==> Generating class report cards for section: {}, exam: {}", sectionId, examId);
        
        // TODO: Get all students in section and generate report cards
        List<StudentReportCardResponse> reportCards = new ArrayList<>();
        
        log.info("<== Generated {} report cards", reportCards.size());
        
        return ApiResponse.success("Class report cards generated successfully", reportCards);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ExamAnalyticsResponse> getExamAnalytics(Long examId) {
        log.info("==> Generating exam analytics: {}", examId);
        
        // TODO: Implement comprehensive analytics
        ExamAnalyticsResponse response = ExamAnalyticsResponse.builder()
            .examId(examId)
            .examName(null)
            .totalStudents(0)
            .studentsAppeared(0)
            .studentsAbsent(0)
            .studentsPassed(0)
            .studentsFailed(0)
            .passPercentage(0.0)
            .averagePercentage(0.0)
            .highestPercentage(0.0)
            .lowestPercentage(0.0)
            .gradeDistribution(new ArrayList<>())
            .subjectAnalytics(new ArrayList<>())
            .build();
        
        log.info("<== Exam analytics generated");
        
        return ApiResponse.success("Exam analytics generated successfully", response);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SubjectAnalyticsResponse> getSubjectAnalytics(Long scheduleId) {
        log.info("==> Generating subject analytics: {}", scheduleId);
        
        // TODO: Implement subject analytics
        SubjectAnalyticsResponse response = SubjectAnalyticsResponse.builder()
            .subjectName(null)
            .examName(null)
            .sectionName(null)
            .totalStudents(0)
            .studentsAppeared(0)
            .averageMarks(0.0)
            .averagePercentage(0.0)
            .highestMarks(0.0)
            .lowestMarks(0.0)
            .passCount(0)
            .failCount(0)
            .passPercentage(0.0)
            .topPerformers(new ArrayList<>())
            .needsAttention(new ArrayList<>())
            .build();
        
        log.info("<== Subject analytics generated");
        
        return ApiResponse.success("Subject analytics generated successfully", response);
    }
    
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
}