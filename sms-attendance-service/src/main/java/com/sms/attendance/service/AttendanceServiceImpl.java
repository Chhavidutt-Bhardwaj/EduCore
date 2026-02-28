package com.sms.attendance.service;

import com.sms.academic.enums.AttendanceStatus;
import com.sms.common.exception.*;
import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import com.sms.academic.model.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.AttendanceService;
import com.sms.student.entity.Student;
import com.sms.student.repository.StudentRepository;
import com.sms.user.entity.School;
import com.sms.user.entity.User;
import com.sms.user.repository.SchoolRepository;
import com.sms.user.repository.UserRepository;
import com.sms.user.security.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {
    
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentLeaveApplicationRepository leaveApplicationRepository;
    private final StudentRepository studentRepository;
    private final SectionRepository sectionRepository;
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    
    @Override
    public ApiResponse<AttendanceResponse> markAttendance(MarkAttendanceRequest request, Long markedBy) {
        log.info("==> Marking attendance for student: {}, date: {}", request.getStudentId(), request.getAttendanceDate());
        
        Long schoolId = TenantContext.getTenantId();
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("School", schoolId.toString()));
        
        Student student = studentRepository.findById(request.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));
        
        User markedByUser = userRepository.findById(markedBy)
            .orElseThrow(() -> new ResourceNotFoundException("User", markedBy.toString()));
        
        // Check if attendance already exists
        if (attendanceRepository.existsByStudentIdAndAttendanceDate(request.getStudentId(), request.getAttendanceDate())) {
            log.warn("Attendance already marked for student: {} on date: {}", request.getStudentId(), request.getAttendanceDate());
            throw new DuplicateResourceException("Attendance", "student and date", 
                request.getStudentId() + " - " + request.getAttendanceDate());
        }
        
        StudentAttendance attendance = StudentAttendance.builder()
            .school(school)
            .student(student)
            .attendanceDate(request.getAttendanceDate())
            .attendanceStatus(AttendanceStatus.valueOf(request.getAttendanceStatus()))
            .remarks(request.getRemarks())
            .markedBy(markedByUser)
            .build();
        
        attendance = attendanceRepository.save(attendance);
        
        log.info("<== Attendance marked successfully for student: {}", request.getStudentId());
        
        return ApiResponse.success("Attendance marked successfully", mapToAttendanceResponse(attendance));
    }
    
    @Override
    public ApiResponse<List<AttendanceResponse>> markBulkAttendance(BulkMarkAttendanceRequest request, Long markedBy) {
        log.info("==> Marking bulk attendance for section: {}, date: {}, count: {}", 
            request.getSectionId(), request.getAttendanceDate(), request.getAttendanceRecords().size());
        
        Long schoolId = TenantContext.getTenantId();
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("School", schoolId.toString()));
        
        User markedByUser = userRepository.findById(markedBy)
            .orElseThrow(() -> new ResourceNotFoundException("User", markedBy.toString()));
        
        // Verify section exists
        Section section = sectionRepository.findById(request.getSectionId())
            .orElseThrow(() -> new ResourceNotFoundException("Section", request.getSectionId().toString()));
        
        List<StudentAttendance> attendanceList = request.getAttendanceRecords().stream()
            .map(record -> {
                Student student = studentRepository.findById(record.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student", record.getStudentId().toString()));
                
                // Check if already exists
                if (attendanceRepository.existsByStudentIdAndAttendanceDate(record.getStudentId(), request.getAttendanceDate())) {
                    log.debug("Skipping duplicate attendance for student: {}", record.getStudentId());
                    return null;
                }
                
                return StudentAttendance.builder()
                    .school(school)
                    .student(student)
                    .attendanceDate(request.getAttendanceDate())
                    .attendanceStatus(AttendanceStatus.valueOf(record.getAttendanceStatus()))
                    .remarks(record.getRemarks())
                    .markedBy(markedByUser)
                    .build();
            })
            .filter(attendance -> attendance != null)
            .collect(Collectors.toList());
        
        List<StudentAttendance> savedAttendance = attendanceRepository.saveAll(attendanceList);
        
        log.info("<== Bulk attendance marked successfully: {} records", savedAttendance.size());
        
        List<AttendanceResponse> responses = savedAttendance.stream()
            .map(this::mapToAttendanceResponse)
            .collect(Collectors.toList());
        
        return ApiResponse.success("Bulk attendance marked successfully", responses);
    }
    
    @Override
    public ApiResponse<AttendanceResponse> updateAttendance(Long attendanceId, MarkAttendanceRequest request) {
        log.info("==> Updating attendance: {}", attendanceId);
        
        StudentAttendance attendance = attendanceRepository.findById(attendanceId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance", attendanceId.toString()));
        
        attendance.setAttendanceStatus(AttendanceStatus.valueOf(request.getAttendanceStatus()));
        attendance.setRemarks(request.getRemarks());
        
        attendance = attendanceRepository.save(attendance);
        
        log.info("<== Attendance updated successfully: {}", attendanceId);
        
        return ApiResponse.success("Attendance updated successfully", mapToAttendanceResponse(attendance));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<AttendanceReportResponse> getDailyAttendanceReport(Long sectionId, LocalDate date) {
        log.info("==> Generating daily attendance report for section: {}, date: {}", sectionId, date);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        // Get all students in section
        List<Student> students = studentRepository.findBySectionId(sectionId);
        
        // Get attendance records for the date
        List<StudentAttendance> attendanceRecords = attendanceRepository.findBySectionIdAndDate(sectionId, date);
        
        Map<AttendanceStatus, Long> statusCounts = attendanceRecords.stream()
            .collect(Collectors.groupingBy(StudentAttendance::getAttendanceStatus, Collectors.counting()));
        
        int totalStudents = students.size();
        int presentCount = statusCounts.getOrDefault(AttendanceStatus.PRESENT, 0L).intValue();
        int absentCount = statusCounts.getOrDefault(AttendanceStatus.ABSENT, 0L).intValue();
        int leaveCount = statusCounts.getOrDefault(AttendanceStatus.ON_LEAVE, 0L).intValue();
        int lateCount = statusCounts.getOrDefault(AttendanceStatus.LATE, 0L).intValue();
        
        double attendancePercentage = totalStudents > 0 ? 
            (double) presentCount / totalStudents * 100 : 0.0;
        
        List<AttendanceResponse> responses = attendanceRecords.stream()
            .map(this::mapToAttendanceResponse)
            .collect(Collectors.toList());
        
        AttendanceReportResponse report = AttendanceReportResponse.builder()
            .sectionId(sectionId)
            .sectionName(section.getSectionName())
            .gradeName(section.getGrade().getGradeName())
            .date(date)
            .totalStudents(totalStudents)
            .presentCount(presentCount)
            .absentCount(absentCount)
            .leaveCount(leaveCount)
            .lateCount(lateCount)
            .attendancePercentage(attendancePercentage)
            .attendanceRecords(responses)
            .build();
        
        log.info("<== Daily attendance report generated: {}% attendance", attendancePercentage);
        
        return ApiResponse.success("Daily attendance report generated successfully", report);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AttendanceResponse>> getStudentAttendance(Long studentId, LocalDate fromDate, LocalDate toDate) {
        log.info("==> Fetching student attendance: {}, from: {}, to: {}", studentId, fromDate, toDate);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        List<StudentAttendance> attendanceRecords = attendanceRepository
            .findByStudentIdAndDateBetween(studentId, fromDate, toDate);
        
        log.debug("Found {} attendance records", attendanceRecords.size());
        
        List<AttendanceResponse> responses = attendanceRecords.stream()
            .map(this::mapToAttendanceResponse)
            .collect(Collectors.toList());
        
        log.info("<== Student attendance fetched: {} records", responses.size());
        
        return ApiResponse.success("Student attendance retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentAttendanceHistoryResponse> getStudentAttendanceHistory(
            Long studentId, LocalDate fromDate, LocalDate toDate) {
        log.info("==> Generating attendance history for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        List<StudentAttendance> records = attendanceRepository
            .findByStudentIdAndDateBetween(studentId, fromDate, toDate);
        
        Map<AttendanceStatus, Long> statusCounts = records.stream()
            .collect(Collectors.groupingBy(StudentAttendance::getAttendanceStatus, Collectors.counting()));
        
        int totalDays = records.size();
        int presentDays = statusCounts.getOrDefault(AttendanceStatus.PRESENT, 0L).intValue();
        int absentDays = statusCounts.getOrDefault(AttendanceStatus.ABSENT, 0L).intValue();
        int leaveDays = statusCounts.getOrDefault(AttendanceStatus.ON_LEAVE, 0L).intValue();
        int lateDays = statusCounts.getOrDefault(AttendanceStatus.LATE, 0L).intValue();
        
        double attendancePercentage = totalDays > 0 ? 
            (double) presentDays / totalDays * 100 : 0.0;
        
        List<AttendanceResponse> responses = records.stream()
            .map(this::mapToAttendanceResponse)
            .collect(Collectors.toList());
        
        StudentAttendanceHistoryResponse history = StudentAttendanceHistoryResponse.builder()
            .studentId(studentId)
            .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
            .fromDate(fromDate)
            .toDate(toDate)
            .totalDays(totalDays)
            .presentDays(presentDays)
            .absentDays(absentDays)
            .leaveDays(leaveDays)
            .lateDays(lateDays)
            .attendancePercentage(attendancePercentage)
            .records(responses)
            .build();
        
        log.info("<== Attendance history generated: {}% attendance", attendancePercentage);
        
        return ApiResponse.success("Attendance history retrieved successfully", history);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AttendanceReportResponse>> getMonthlyAttendanceReport(
            Long sectionId, Integer month, Integer year) {
        log.info("==> Generating monthly attendance report for section: {}, month: {}, year: {}", 
            sectionId, month, year);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        List<StudentAttendance> monthlyRecords = attendanceRepository
            .findBySectionIdAndDateBetween(sectionId, startDate, endDate);
        
        // Group by date
        Map<LocalDate, List<StudentAttendance>> recordsByDate = monthlyRecords.stream()
            .collect(Collectors.groupingBy(StudentAttendance::getAttendanceDate));
        
        List<AttendanceReportResponse> dailyReports = recordsByDate.entrySet().stream()
            .map(entry -> {
                LocalDate date = entry.getKey();
                List<StudentAttendance> dayRecords = entry.getValue();
                
                Map<AttendanceStatus, Long> statusCounts = dayRecords.stream()
                    .collect(Collectors.groupingBy(StudentAttendance::getAttendanceStatus, Collectors.counting()));
                
                int presentCount = statusCounts.getOrDefault(AttendanceStatus.PRESENT, 0L).intValue();
                int totalStudents = dayRecords.size();
                
                double attendancePercentage = totalStudents > 0 ? 
                    (double) presentCount / totalStudents * 100 : 0.0;
                
                return AttendanceReportResponse.builder()
                    .sectionId(sectionId)
                    .sectionName(section.getSectionName())
                    .gradeName(section.getGrade().getGradeName())
                    .date(date)
                    .totalStudents(totalStudents)
                    .presentCount(presentCount)
                    .absentCount(statusCounts.getOrDefault(AttendanceStatus.ABSENT, 0L).intValue())
                    .leaveCount(statusCounts.getOrDefault(AttendanceStatus.ON_LEAVE, 0L).intValue())
                    .lateCount(statusCounts.getOrDefault(AttendanceStatus.LATE, 0L).intValue())
                    .attendancePercentage(attendancePercentage)
                    .build();
            })
            .sorted((r1, r2) -> r1.getDate().compareTo(r2.getDate()))
            .collect(Collectors.toList());
        
        log.info("<== Monthly attendance report generated: {} days", dailyReports.size());
        
        return ApiResponse.success("Monthly attendance report generated successfully", dailyReports);
    }
    
    @Override
    public ApiResponse<LeaveApplicationResponse> applyLeave(ApplyLeaveRequest request) {
        log.info("==> Applying leave for student: {}, from: {}, to: {}", 
            request.getStudentId(), request.getFromDate(), request.getToDate());
        
        Long schoolId = TenantContext.getTenantId();
        School school = schoolRepository.findById(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("School", schoolId.toString()));
        
        Student student = studentRepository.findById(request.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));
        
        // Validate dates
        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new InvalidRequestException("To date must be after from date");
        }
        
        // Calculate total days
        long totalDays = ChronoUnit.DAYS.between(request.getFromDate(), request.getToDate()) + 1;
        
        StudentLeaveApplication leaveApplication = StudentLeaveApplication.builder()
            .school(school)
            .student(student)
            .fromDate(request.getFromDate())
            .toDate(request.getToDate())
            .totalDays(BigDecimal.valueOf(totalDays))
            .reason(request.getReason())
            .attachmentUrl(request.getAttachmentUrl())
            .status(LeaveStatus.PENDING)
            .build();
        
        leaveApplication = leaveApplicationRepository.save(leaveApplication);
        
        log.info("<== Leave application submitted successfully: {}", leaveApplication.getId());
        
        return ApiResponse.success("Leave application submitted successfully", 
            mapToLeaveApplicationResponse(leaveApplication));
    }
    
    @Override
    public ApiResponse<LeaveApplicationResponse> approveLeave(ApproveLeaveRequest request, Long approvedBy) {
        log.info("==> Approving leave application: {}, status: {}", 
            request.getLeaveApplicationId(), request.getStatus());
        
        StudentLeaveApplication leaveApplication = leaveApplicationRepository
            .findById(request.getLeaveApplicationId())
            .orElseThrow(() -> new ResourceNotFoundException("Leave Application", 
                request.getLeaveApplicationId().toString()));
        
        User approvedByUser = userRepository.findById(approvedBy)
            .orElseThrow(() -> new ResourceNotFoundException("User", approvedBy.toString()));
        
        leaveApplication.setStatus(LeaveStatus.valueOf(request.getStatus()));
        leaveApplication.setApprovedBy(approvedByUser);
        leaveApplication.setApprovedDate(LocalDate.now());
        leaveApplication.setRemarks(request.getRemarks());
        
        // If approved, mark attendance as ON_LEAVE for those dates
        if (LeaveStatus.APPROVED.equals(leaveApplication.getStatus())) {
            log.debug("Marking attendance as ON_LEAVE from {} to {}", 
                leaveApplication.getFromDate(), leaveApplication.getToDate());
            
            LocalDate currentDate = leaveApplication.getFromDate();
            while (!currentDate.isAfter(leaveApplication.getToDate())) {
                // Check if attendance already exists
                if (!attendanceRepository.existsByStudentIdAndAttendanceDate(
                        leaveApplication.getStudent().getId(), currentDate)) {
                    
                    StudentAttendance attendance = StudentAttendance.builder()
                        .school(leaveApplication.getSchool())
                        .student(leaveApplication.getStudent())
                        .attendanceDate(currentDate)
                        .attendanceStatus(AttendanceStatus.ON_LEAVE)
                        .remarks("Approved leave: " + leaveApplication.getReason())
                        .markedBy(approvedByUser)
                        .build();
                    
                    attendanceRepository.save(attendance);
                }
                currentDate = currentDate.plusDays(1);
            }
        }
        
        leaveApplication = leaveApplicationRepository.save(leaveApplication);
        
        log.info("<== Leave application processed: {}", leaveApplication.getStatus());
        
        return ApiResponse.success("Leave application processed successfully", 
            mapToLeaveApplicationResponse(leaveApplication));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<LeaveApplicationResponse>> getStudentLeaves(Long studentId) {
        log.info("==> Fetching leave applications for student: {}", studentId);
        
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));
        
        List<StudentLeaveApplication> leaves = leaveApplicationRepository
            .findByStudentIdOrderByCreatedAtDesc(studentId);
        
        log.debug("Found {} leave applications", leaves.size());
        
        List<LeaveApplicationResponse> responses = leaves.stream()
            .map(this::mapToLeaveApplicationResponse)
            .collect(Collectors.toList());
        
        log.info("<== Leave applications retrieved: {} records", responses.size());
        
        return ApiResponse.success("Leave applications retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<LeaveApplicationResponse>> getPendingLeaves(Long sectionId) {
        log.info("==> Fetching pending leave applications for section: {}", sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        List<StudentLeaveApplication> leaves = leaveApplicationRepository
            .findBySectionIdAndStatus(sectionId, LeaveStatus.PENDING);
        
        log.debug("Found {} pending leave applications", leaves.size());
        
        List<LeaveApplicationResponse> responses = leaves.stream()
            .map(this::mapToLeaveApplicationResponse)
            .collect(Collectors.toList());
        
        log.info("<== Pending leave applications retrieved: {} records", responses.size());
        
        return ApiResponse.success("Pending leave applications retrieved successfully", responses);
    }
    
    private AttendanceResponse mapToAttendanceResponse(StudentAttendance attendance) {
        return AttendanceResponse.builder()
            .id(attendance.getId())
            .studentId(attendance.getStudent().getId())
            .studentName(attendance.getStudent().getUser().getFirstName() + " " + 
                attendance.getStudent().getUser().getLastName())
            .admissionNumber(attendance.getStudent().getAdmissionNumber())
            .rollNumber(attendance.getStudent().getRollNumber())
            .attendanceDate(attendance.getAttendanceDate())
            .attendanceStatus(attendance.getAttendanceStatus().toString())
            .remarks(attendance.getRemarks())
            .markedByName(attendance.getMarkedBy() != null ? 
                attendance.getMarkedBy().getFirstName() + " " + attendance.getMarkedBy().getLastName() : null)
            .markedAt(attendance.getCreatedAt())
            .build();
    }
    
    private LeaveApplicationResponse mapToLeaveApplicationResponse(StudentLeaveApplication leave) {
        return LeaveApplicationResponse.builder()
            .id(leave.getId())
            .studentId(leave.getStudent().getId())
            .studentName(leave.getStudent().getUser().getFirstName() + " " + 
                leave.getStudent().getUser().getLastName())
            .admissionNumber(leave.getStudent().getAdmissionNumber())
            .fromDate(leave.getFromDate())
            .toDate(leave.getToDate())
            .totalDays(leave.getTotalDays().intValue())
            .reason(leave.getReason())
            .attachmentUrl(leave.getAttachmentUrl())
            .status(leave.getStatus().toString())
            .approvedByName(leave.getApprovedBy() != null ? 
                leave.getApprovedBy().getFirstName() + " " + leave.getApprovedBy().getLastName() : null)
            .approvedDate(leave.getApprovedDate())
            .remarks(leave.getRemarks())
            .appliedAt(leave.getCreatedAt())
            .build();
    }
}