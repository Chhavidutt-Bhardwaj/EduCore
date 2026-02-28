// File: sms-student-service/src/main/java/com/sms/student/controller/StudentController.java
package com.sms.student.controller;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.*;
import com.sms.student.dto.response.*;
import com.sms.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    
    @PostMapping("/admit")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentResponse>> admitStudent(@Valid @RequestBody AdmitStudentRequest request) {
        log.info("POST /api/students/admit - Admission number: {}", request.getAdmissionNumber());
        ApiResponse<StudentResponse> response = studentService.admitStudent(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long studentId) {
        log.info("GET /api/students/{}", studentId);
        ApiResponse<StudentResponse> response = studentService.getStudentById(studentId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/admission/{admissionNumber}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByAdmissionNumber(
            @PathVariable String admissionNumber) {
        log.info("GET /api/students/admission/{}", admissionNumber);
        ApiResponse<StudentResponse> response = studentService.getStudentByAdmissionNumber(admissionNumber);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents(
            @RequestParam(required = false) String status,
            Pageable pageable) {
        log.info("GET /api/students - Status: {}", status);
        ApiResponse<List<StudentResponse>> response = studentService.getAllStudents(status, pageable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> searchStudents(
            @RequestParam String query,
            Pageable pageable) {
        log.info("GET /api/students/search - Query: {}", query);
        ApiResponse<List<StudentResponse>> response = studentService.searchStudents(query, pageable);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable Long studentId,
            @Valid @RequestBody UpdateStudentRequest request) {
        log.info("PUT /api/students/{}", studentId);
        ApiResponse<StudentResponse> response = studentService.updateStudent(studentId, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{studentId}/status")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> updateStudentStatus(
            @PathVariable Long studentId,
            @RequestParam String status) {
        log.info("PUT /api/students/{}/status - New status: {}", studentId, status);
        ApiResponse<Void> response = studentService.updateStudentStatus(studentId, status);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> transferStudent(@Valid @RequestBody TransferStudentRequest request) {
        log.info("POST /api/students/transfer - Student: {}", request.getStudentId());
        ApiResponse<Void> response = studentService.transferStudent(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentStatisticsResponse>> getStatistics() {
        log.info("GET /api/students/statistics");
        ApiResponse<StudentStatisticsResponse> response = studentService.getStudentStatistics();
        return ResponseEntity.ok(response);
    }
}