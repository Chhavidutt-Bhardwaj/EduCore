package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.CreateGradeRequest;
import com.sms.academic.dto.response.GradeResponse;
import com.sms.academic.model.Grade;
import com.sms.academic.repository.GradeRepository;
import com.sms.academic.repository.SectionRepository;
import com.sms.academic.service.GradeService;
import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GradeServiceImpl implements GradeService {
    
    private final GradeRepository gradeRepository;
    private final SectionRepository sectionRepository;
    
    @Override
    public ApiResponse<GradeResponse> createGrade(CreateGradeRequest request) {
        log.info("==> Creating grade: {}", request.getGradeName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Check if grade code already exists
        if (gradeRepository.existsBySchoolIdAndGradeCode(schoolId, request.getGradeCode())) {
            log.warn("Grade code already exists: {}", request.getGradeCode());
            throw new DuplicateResourceException("Grade", "grade code", request.getGradeCode());
        }
        
        Grade grade = Grade.builder()
            .schoolId(schoolId)
            .gradeName(request.getGradeName())
            .gradeCode(request.getGradeCode())
            .gradeOrder(request.getGradeOrder())
            .description(request.getDescription())
            .isActive(true)
            .build();
        
        grade = gradeRepository.save(grade);
        
        log.info("<== Grade created successfully: {} (ID: {})", grade.getGradeName(), grade.getId());
        
        return ApiResponse.success("Grade created successfully", mapToGradeResponse(grade));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<GradeResponse> getGradeById(Long gradeId) {
        log.info("==> Fetching grade by ID: {}", gradeId);
        
        Grade grade = gradeRepository.findById(gradeId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeId.toString()));
        
        log.info("<== Grade retrieved: {}", grade.getGradeName());
        
        return ApiResponse.success("Grade retrieved successfully", mapToGradeResponse(grade));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<GradeResponse>> getAllGrades() {
        log.info("==> Fetching all grades");
        
        Long schoolId = TenantContext.getTenantId();
        
        List<Grade> grades = gradeRepository.findBySchoolIdAndIsActiveTrueOrderByGradeOrder(schoolId);
        
        log.debug("Found {} grades", grades.size());
        
        List<GradeResponse> responses = grades.stream()
            .map(this::mapToGradeResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} grades", responses.size());
        
        return ApiResponse.success("Grades retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<GradeResponse> updateGrade(Long gradeId, CreateGradeRequest request) {
        log.info("==> Updating grade: {}", gradeId);
        
        Grade grade = gradeRepository.findById(gradeId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeId.toString()));
        
        grade.setGradeName(request.getGradeName());
        grade.setGradeCode(request.getGradeCode());
        grade.setGradeOrder(request.getGradeOrder());
        grade.setDescription(request.getDescription());
        
        grade = gradeRepository.save(grade);
        
        log.info("<== Grade updated successfully: {}", grade.getGradeName());
        
        return ApiResponse.success("Grade updated successfully", mapToGradeResponse(grade));
    }
    
    @Override
    public ApiResponse<Void> deleteGrade(Long gradeId) {
        log.info("==> Deleting grade: {}", gradeId);
        
        Grade grade = gradeRepository.findById(gradeId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeId.toString()));
        
        // Soft delete
        grade.setIsActive(false);
        gradeRepository.save(grade);
        
        log.info("<== Grade deleted: {}", grade.getGradeName());
        
        return ApiResponse.success("Grade deleted successfully");
    }
    
    private GradeResponse mapToGradeResponse(Grade grade) {
        // Count sections and students for this grade (you may need to implement these queries)
        // For now, setting dummy values
        
        return GradeResponse.builder()
            .id(grade.getId())
            .gradeName(grade.getGradeName())
            .gradeCode(grade.getGradeCode())
            .gradeOrder(grade.getGradeOrder())
            .description(grade.getDescription())
            .totalSections(0) // TODO: Implement actual count
            .totalStudents(0) // TODO: Implement actual count
            .isActive(grade.getIsActive())
            .build();
    }
}