// File: sms-student-service/src/main/java/com/sms/student/controller/EnrollmentController.java
package com.sms.student.controller;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.EnrollStudentRequest;
import com.sms.student.dto.request.PromoteStudentRequest;
import com.sms.student.dto.response.StudentEnrollmentResponse;
import com.sms.student.dto.response.StudentResponse;
import com.sms.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/students/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    
    private final StudentService studentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentEnrollmentResponse>> enrollStudent(
            @Valid @RequestBody EnrollStudentRequest request) {
        log.info("POST /api/students/enrollments - Student: {}", request.getStudentId());
        ApiResponse<StudentEnrollmentResponse> response = studentService.enrollStudent(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}/current")
    public ResponseEntity<ApiResponse<StudentEnrollmentResponse>> getCurrentEnrollment(
            @PathVariable Long studentId) {
        log.info("GET /api/students/enrollments/student/{}/current", studentId);
        ApiResponse<StudentEnrollmentResponse> response = studentService.getCurrentEnrollment(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}/history")
    public ResponseEntity<ApiResponse<List<StudentEnrollmentResponse>>> getEnrollmentHistory(
            @PathVariable Long studentId) {
        log.info("GET /api/students/enrollments/student/{}/history", studentId);
        ApiResponse<List<StudentEnrollmentResponse>> response = studentService.getStudentEnrollmentHistory(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/section/{sectionId}")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getSectionStudents(
            @PathVariable Long sectionId) {
        log.info("GET /api/students/enrollments/section/{}", sectionId);
        ApiResponse<List<StudentResponse>> response = studentService.getSectionStudents(sectionId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/promote")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentEnrollmentResponse>> promoteStudent(
            @Valid @RequestBody PromoteStudentRequest request) {
        log.info("POST /api/students/enrollments/promote - Student: {}", request.getStudentId());
        ApiResponse<StudentEnrollmentResponse> response = studentService.promoteStudent(request);
        return ResponseEntity.ok(response);
    }
}