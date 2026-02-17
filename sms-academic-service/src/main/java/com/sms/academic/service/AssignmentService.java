package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.*;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AssignmentService {
    ApiResponse<AssignmentResponse> createAssignment(CreateAssignmentRequest request);
    ApiResponse<AssignmentResponse> getAssignmentById(Long assignmentId);
    ApiResponse<List<AssignmentResponse>> getAssignmentsBySection(Long sectionId, Long subjectId, Pageable pageable);
    ApiResponse<List<AssignmentResponse>> getTeacherAssignments(Long teacherId, Pageable pageable);
    ApiResponse<List<AssignmentResponse>> getStudentAssignments(Long studentId, String status, Pageable pageable);
    ApiResponse<AssignmentResponse> updateAssignment(Long assignmentId, UpdateAssignmentRequest request);
    ApiResponse<Void> deleteAssignment(Long assignmentId);
    
    // Submissions
    ApiResponse<AssignmentSubmissionResponse> submitAssignment(SubmitAssignmentRequest request);
    ApiResponse<AssignmentSubmissionResponse> gradeSubmission(GradeSubmissionRequest request);
    ApiResponse<List<AssignmentSubmissionResponse>> getAssignmentSubmissions(Long assignmentId);
    ApiResponse<AssignmentSubmissionResponse> getStudentSubmission(Long assignmentId, Long studentId);
    ApiResponse<AssignmentSubmissionResponse> updateSubmission(Long submissionId, UpdateSubmissionRequest request);
}