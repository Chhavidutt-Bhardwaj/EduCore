// File: sms-student-service/src/main/java/com/sms/student/controller/HealthRecordController.java
package com.sms.student.controller;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.HealthRecordRequest;
import com.sms.student.dto.response.StudentHealthRecordResponse;
import com.sms.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/students/health")
@RequiredArgsConstructor
public class HealthRecordController {
    
    private final StudentService studentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentHealthRecordResponse>> createOrUpdateHealthRecord(
            @Valid @RequestBody HealthRecordRequest request) {
        log.info("POST /api/students/health - Student: {}", request.getStudentId());
        ApiResponse<StudentHealthRecordResponse> response = studentService.createOrUpdateHealthRecord(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<StudentHealthRecordResponse>> getHealthRecord(
            @PathVariable Long studentId) {
        log.info("GET /api/students/health/student/{}", studentId);
        ApiResponse<StudentHealthRecordResponse> response = studentService.getHealthRecord(studentId);
        return ResponseEntity.ok(response);
    }
}