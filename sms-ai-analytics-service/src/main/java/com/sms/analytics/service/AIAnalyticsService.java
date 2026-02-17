package com.sms.analytics.service;

import com.sms.common.response.ApiResponse;
import com.sms.analytics.dto.response.*;

import java.util.List;

public interface AIAnalyticsService {
    // Student Performance Prediction
    ApiResponse<StudentPerformancePredictionResponse> predictStudentPerformance(Long studentId, Long academicYearId);
    ApiResponse<List<StudentAtRiskResponse>> identifyAtRiskStudents(Long sectionId, Long academicYearId);
    ApiResponse<DropoutPredictionResponse> predictDropoutRisk(Long studentId);
    
    // Teacher Performance Analytics
    ApiResponse<TeacherPerformanceAnalyticsResponse> analyzeTeacherPerformance(Long teacherId, Long academicYearId);
    ApiResponse<List<TeacherEffectivenessResponse>> rankTeachersByEffectiveness(Long academicYearId);
    
    // Financial Analytics
    ApiResponse<FeeCollectionPredictionResponse> predictFeeCollection(Long academicYearId, Integer month);
    ApiResponse<List<FeeDefaulterPredictionResponse>> predictFeeDefaulters(Long academicYearId);
    ApiResponse<FinancialForecastResponse> generateFinancialForecast(Long academicYearId);
    
    // Academic Analytics
    ApiResponse<SubjectDifficultyAnalysisResponse> analyzeSubjectDifficulty(Long subjectId, Long academicYearId);
    ApiResponse<CurriculumEffectivenessResponse> evaluateCurriculumEffectiveness(Long gradeId, Long academicYearId);
    ApiResponse<ExamDifficultyAnalysisResponse> analyzeExamDifficulty(Long examId);
    
    // Recommendation Engine
    ApiResponse<List<PersonalizedLearningRecommendation>> generateLearningRecommendations(Long studentId);
    ApiResponse<List<CareerRecommendation>> generateCareerRecommendations(Long studentId);
    ApiResponse<List<SubjectRecommendation>> recommendElectiveSubjects(Long studentId);
    
    // Natural Language Queries
    ApiResponse<QueryResponse> processNaturalLanguageQuery(String query, Long userId);
    
    // Insights & Trends
    ApiResponse<List<TrendInsight>> getSchoolTrends(Long schoolId, String period);
    ApiResponse<AnomalyDetectionResponse> detectAnomalies(Long schoolId, String dataType);
}