// File: sms-student-service/src/main/java/com/sms/student/controller/GuardianController.java
package com.sms.student.controller;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.AddGuardianRequest;
import com.sms.student.dto.request.UpdateGuardianRequest;
import com.sms.student.dto.response.GuardianResponse;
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
@RequestMapping("/api/students/guardians")
@RequiredArgsConstructor
public class GuardianController {
    
    private final StudentService studentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GuardianResponse>> addGuardian(
            @Valid @RequestBody AddGuardianRequest request) {
        log.info("POST /api/students/guardians - Student: {}", request.getStudentId());
        ApiResponse<GuardianResponse> response = studentService.addGuardian(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<GuardianResponse>>> getStudentGuardians(
            @PathVariable Long studentId) {
        log.info("GET /api/students/guardians/student/{}", studentId);
        ApiResponse<List<GuardianResponse>> response = studentService.getStudentGuardians(studentId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{guardianId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<GuardianResponse>> updateGuardian(
            @PathVariable Long guardianId,
            @Valid @RequestBody UpdateGuardianRequest request) {
        log.info("PUT /api/students/guardians/{}", guardianId);
        ApiResponse<GuardianResponse> response = studentService.updateGuardian(guardianId, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{guardianId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> deleteGuardian(@PathVariable Long guardianId) {
        log.info("DELETE /api/students/guardians/{}", guardianId);
        ApiResponse<Void> response = studentService.deleteGuardian(guardianId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{guardianId}/set-primary")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> setPrimaryGuardian(@PathVariable Long guardianId) {
        log.info("PUT /api/students/guardians/{}/set-primary", guardianId);
        ApiResponse<Void> response = studentService.setPrimaryGuardian(guardianId);
        return ResponseEntity.ok(response);
    }
}