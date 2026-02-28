// File: sms-student-service/src/main/java/com/sms/student/controller/DocumentController.java
package com.sms.student.controller;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.UploadDocumentRequest;
import com.sms.student.dto.response.StudentDocumentResponse;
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
@RequestMapping("/api/students/documents")
@RequiredArgsConstructor
public class DocumentController {
    
    private final StudentService studentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<StudentDocumentResponse>> uploadDocument(
            @Valid @RequestBody UploadDocumentRequest request) {
        log.info("POST /api/students/documents - Student: {}", request.getStudentId());
        ApiResponse<StudentDocumentResponse> response = studentService.uploadDocument(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<StudentDocumentResponse>>> getStudentDocuments(
            @PathVariable Long studentId) {
        log.info("GET /api/students/documents/student/{}", studentId);
        ApiResponse<List<StudentDocumentResponse>> response = studentService.getStudentDocuments(studentId);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{documentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'PRINCIPAL')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long documentId) {
        log.info("DELETE /api/students/documents/{}", documentId);
        ApiResponse<Void> response = studentService.deleteDocument(documentId);
        return ResponseEntity.ok(response);
    }
}