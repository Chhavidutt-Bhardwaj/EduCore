package com.sms.student.service;

import com.sms.common.response.ApiResponse;
import com.sms.student.dto.request.*;
import com.sms.student.dto.response.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {
    // Student CRUD
    ApiResponse<StudentResponse> admitStudent(AdmitStudentRequest request);
    ApiResponse<StudentResponse> getStudentById(Long studentId);
    ApiResponse<StudentResponse> getStudentByAdmissionNumber(String admissionNumber);
    ApiResponse<List<StudentResponse>> getAllStudents(String status, Pageable pageable);
    ApiResponse<List<StudentResponse>> searchStudents(String search, Pageable pageable);
    ApiResponse<StudentResponse> updateStudent(Long studentId, UpdateStudentRequest request);
    ApiResponse<Void> updateStudentStatus(Long studentId, String status);
    
    // Enrollment Management
    ApiResponse<StudentEnrollmentResponse> enrollStudent(EnrollStudentRequest request);
    ApiResponse<StudentEnrollmentResponse> getCurrentEnrollment(Long studentId);
    ApiResponse<List<StudentEnrollmentResponse>> getStudentEnrollmentHistory(Long studentId);
    ApiResponse<List<StudentResponse>> getSectionStudents(Long sectionId);
    ApiResponse<StudentEnrollmentResponse> promoteStudent(PromoteStudentRequest request);
    ApiResponse<Void> transferStudent(TransferStudentRequest request);
    
    // Guardian Management
    ApiResponse<GuardianResponse> addGuardian(AddGuardianRequest request);
    ApiResponse<List<GuardianResponse>> getStudentGuardians(Long studentId);
    ApiResponse<GuardianResponse> updateGuardian(Long guardianId, UpdateGuardianRequest request);
    ApiResponse<Void> deleteGuardian(Long guardianId);
    ApiResponse<Void> setPrimaryGuardian(Long guardianId);
    
    // Document Management
    ApiResponse<StudentDocumentResponse> uploadDocument(UploadDocumentRequest request);
    ApiResponse<List<StudentDocumentResponse>> getStudentDocuments(Long studentId);
    ApiResponse<Void> deleteDocument(Long documentId);
    
    // Health Record
    ApiResponse<StudentHealthRecordResponse> createOrUpdateHealthRecord(HealthRecordRequest request);
    ApiResponse<StudentHealthRecordResponse> getHealthRecord(Long studentId);
    
    // Statistics
    ApiResponse<StudentStatisticsResponse> getStudentStatistics();
}