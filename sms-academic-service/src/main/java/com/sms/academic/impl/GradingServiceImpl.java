// File: sms-academic-service/src/main/java/com/sms/academic/impl/GradingServiceImpl.java
package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.CreateGradingScaleRequest;
import com.sms.academic.dto.request.GradeScaleDetailRequest;
import com.sms.academic.dto.response.GradeScaleDetailResponse;
import com.sms.academic.dto.response.GradingScaleResponse;
import com.sms.academic.entity.GradeScaleDetail;
import com.sms.academic.entity.GradingScale;
import com.sms.academic.repository.GradeScaleDetailRepository;
import com.sms.academic.repository.GradingScaleRepository;
import com.sms.academic.service.GradingService;
import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GradingServiceImpl implements GradingService {
    
    private final GradingScaleRepository gradingScaleRepository;
    private final GradeScaleDetailRepository gradeScaleDetailRepository;
    
    @Override
    public ApiResponse<GradingScaleResponse> createGradingScale(CreateGradingScaleRequest request) {
        log.info("==> Creating grading scale: {}", request.getScaleName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // If this is marked as default, unmark all other defaults
        if (request.getIsDefault() != null && request.getIsDefault()) {
            gradingScaleRepository.unmarkAllDefaultScales(schoolId);
        }
        
        GradingScale gradingScale = GradingScale.builder()
            .schoolId(schoolId)
            .scaleName(request.getScaleName())
            .description(request.getDescription())
            .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
            .isActive(true)
            .build();
        
        gradingScale = gradingScaleRepository.save(gradingScale);
        
        // Create grade scale details
        List<GradeScaleDetail> details = new ArrayList<>();
        if (request.getGradeDetails() != null) {
            for (GradeScaleDetailRequest detailRequest : request.getGradeDetails()) {
                GradeScaleDetail detail = GradeScaleDetail.builder()
                    .gradingScaleId(gradingScale.getId())
                    .gradeLetter(detailRequest.getGradeLetter())
                    .minPercentage(detailRequest.getMinPercentage())
                    .maxPercentage(detailRequest.getMaxPercentage())
                    .gradePoint(detailRequest.getGradePoint())
                    .description(detailRequest.getDescription())
                    .sequenceOrder(detailRequest.getSequenceOrder())
                    .build();
                details.add(detail);
            }
            gradeScaleDetailRepository.saveAll(details);
        }
        
        log.info("<== Grading scale created: {} (ID: {})", gradingScale.getScaleName(), gradingScale.getId());
        
        return ApiResponse.success("Grading scale created successfully", 
            mapToGradingScaleResponse(gradingScale, details));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<GradingScaleResponse>> getAllGradingScales() {
        log.info("==> Fetching all grading scales");
        
        Long schoolId = TenantContext.getTenantId();
        
        List<GradingScale> gradingScales = gradingScaleRepository
            .findBySchoolIdAndIsActiveTrueOrderByScaleName(schoolId);
        
        log.debug("Found {} grading scales", gradingScales.size());
        
        List<GradingScaleResponse> responses = gradingScales.stream()
            .map(scale -> {
                List<GradeScaleDetail> details = gradeScaleDetailRepository
                    .findByGradingScaleIdOrderBySequenceOrder(scale.getId());
                return mapToGradingScaleResponse(scale, details);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} grading scales", responses.size());
        
        return ApiResponse.success("Grading scales retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<GradingScaleResponse> getGradingScaleById(Long scaleId) {
        log.info("==> Fetching grading scale by ID: {}", scaleId);
        
        GradingScale gradingScale = gradingScaleRepository.findById(scaleId)
            .orElseThrow(() -> new ResourceNotFoundException("Grading scale", scaleId.toString()));
        
        List<GradeScaleDetail> details = gradeScaleDetailRepository
            .findByGradingScaleIdOrderBySequenceOrder(scaleId);
        
        log.info("<== Grading scale retrieved: {}", gradingScale.getScaleName());
        
        return ApiResponse.success("Grading scale retrieved successfully", 
            mapToGradingScaleResponse(gradingScale, details));
    }
    
    @Override
    public ApiResponse<GradingScaleResponse> updateGradingScale(Long scaleId, CreateGradingScaleRequest request) {
        log.info("==> Updating grading scale: {}", scaleId);
        
        GradingScale gradingScale = gradingScaleRepository.findById(scaleId)
            .orElseThrow(() -> new ResourceNotFoundException("Grading scale", scaleId.toString()));
        
        gradingScale.setScaleName(request.getScaleName());
        gradingScale.setDescription(request.getDescription());
        
        gradingScale = gradingScaleRepository.save(gradingScale);
        
        // Update grade scale details
        // Delete existing details
        gradeScaleDetailRepository.deleteByGradingScaleId(scaleId);
        
        // Create new details
        List<GradeScaleDetail> details = new ArrayList<>();
        if (request.getGradeDetails() != null) {
            for (GradeScaleDetailRequest detailRequest : request.getGradeDetails()) {
                GradeScaleDetail detail = GradeScaleDetail.builder()
                    .gradingScaleId(gradingScale.getId())
                    .gradeLetter(detailRequest.getGradeLetter())
                    .minPercentage(detailRequest.getMinPercentage())
                    .maxPercentage(detailRequest.getMaxPercentage())
                    .gradePoint(detailRequest.getGradePoint())
                    .description(detailRequest.getDescription())
                    .sequenceOrder(detailRequest.getSequenceOrder())
                    .build();
                details.add(detail);
            }
            gradeScaleDetailRepository.saveAll(details);
        }
        
        log.info("<== Grading scale updated: {}", gradingScale.getScaleName());
        
        return ApiResponse.success("Grading scale updated successfully", 
            mapToGradingScaleResponse(gradingScale, details));
    }
    
    @Override
    public ApiResponse<Void> setDefaultGradingScale(Long scaleId) {
        log.info("==> Setting default grading scale: {}", scaleId);
        
        Long schoolId = TenantContext.getTenantId();
        
        GradingScale gradingScale = gradingScaleRepository.findById(scaleId)
            .orElseThrow(() -> new ResourceNotFoundException("Grading scale", scaleId.toString()));
        
        // Unmark all default scales
        gradingScaleRepository.unmarkAllDefaultScales(schoolId);
        
        // Mark this scale as default
        gradingScale.setIsDefault(true);
        gradingScaleRepository.save(gradingScale);
        
        log.info("<== Default grading scale set: {}", gradingScale.getScaleName());
        
        return ApiResponse.success("Default grading scale set successfully");
    }
    
    @Override
    public ApiResponse<Void> deleteGradingScale(Long scaleId) {
        log.info("==> Deleting grading scale: {}", scaleId);
        
        GradingScale gradingScale = gradingScaleRepository.findById(scaleId)
            .orElseThrow(() -> new ResourceNotFoundException("Grading scale", scaleId.toString()));
        
        if (gradingScale.getIsDefault()) {
            throw new InvalidRequestException("Cannot delete default grading scale");
        }
        
        // Soft delete
        gradingScale.setIsActive(false);
        gradingScaleRepository.save(gradingScale);
        
        log.info("<== Grading scale deleted: {}", gradingScale.getScaleName());
        
        return ApiResponse.success("Grading scale deleted successfully");
    }
    
    private GradingScaleResponse mapToGradingScaleResponse(GradingScale gradingScale, 
                                                           List<GradeScaleDetail> details) {
        List<GradeScaleDetailResponse> detailResponses = details.stream()
            .map(detail -> GradeScaleDetailResponse.builder()
                .id(detail.getId())
                .gradeLetter(detail.getGradeLetter())
                .minPercentage(detail.getMinPercentage())
                .maxPercentage(detail.getMaxPercentage())
                .gradePoint(detail.getGradePoint())
                .description(detail.getDescription())
                .sequenceOrder(detail.getSequenceOrder())
                .build())
            .collect(Collectors.toList());
        
        return GradingScaleResponse.builder()
            .id(gradingScale.getId())
            .scaleName(gradingScale.getScaleName())
            .description(gradingScale.getDescription())
            .isDefault(gradingScale.getIsDefault())
            .isActive(gradingScale.getIsActive())
            .gradeDetails(detailResponses)
            .build();
    }
}