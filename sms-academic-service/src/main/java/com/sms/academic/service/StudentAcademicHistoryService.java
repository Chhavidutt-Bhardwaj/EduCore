package com.sms.academic.service;

import com.sms.common.response.ApiResponse;
import com.sms.academic.dto.response.*;

import java.util.List;

public interface StudentAcademicHistoryService {
    ApiResponse<StudentAcademicProfileResponse> getStudentAcademicProfile(Long studentId);
    ApiResponse<List<AcademicYearSummaryResponse>> getStudentAcademicHistory(Long studentId);
    ApiResponse<TermWisePerformanceResponse> getTermWisePerformance(Long studentId, Long academicYearId);
    ApiResponse<SubjectWisePerformanceResponse> getSubjectWisePerformance(Long studentId, Long academicYearId);
    ApiResponse<AttendanceSummaryResponse> getAttendanceSummary(Long studentId, Long academicYearId);
    ApiResponse<List<ExamPerformanceResponse>> getExamPerformanceHistory(Long studentId);
    ApiResponse<List<AssignmentPerformanceResponse>> getAssignmentPerformance(Long studentId, Long academicYearId);
    ApiResponse<StudentRankingResponse> getStudentRanking(Long studentId, Long examId);
    ApiResponse<StudentProgressReportResponse> generateProgressReport(Long studentId, Long academicYearId);
    ApiResponse<StudentTranscriptResponse> generateTranscript(Long studentId);
}