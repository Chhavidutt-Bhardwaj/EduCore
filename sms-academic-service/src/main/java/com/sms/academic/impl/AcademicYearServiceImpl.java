package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.CreateAcademicYearRequest;
import com.sms.academic.dto.request.CreateTermRequest;
import com.sms.academic.dto.response.AcademicYearResponse;
import com.sms.academic.dto.response.TermResponse;
import com.sms.academic.model.AcademicYear;
import com.sms.academic.model.Term;
import com.sms.academic.repository.AcademicYearRepository;
import com.sms.academic.repository.TermRepository;
import com.sms.academic.service.AcademicYearService;
import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.InvalidRequestException;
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
public class AcademicYearServiceImpl implements AcademicYearService {
    
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    
    @Override
    public ApiResponse<AcademicYearResponse> createAcademicYear(CreateAcademicYearRequest request) {
        log.info("==> Creating academic year: {}", request.getYearName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidRequestException("End date must be after start date");
        }
        
        // Check if year already exists
        if (academicYearRepository.existsBySchoolIdAndYearName(schoolId, request.getYearName())) {
            log.warn("Academic year already exists: {}", request.getYearName());
            throw new DuplicateResourceException("Academic year", "year name", request.getYearName());
        }
        
        // If this should be the current year, unmark all other current years
        if (request.getIsCurrent() != null && request.getIsCurrent()) {
            academicYearRepository.unmarkAllCurrentYears(schoolId);
        }
        
        AcademicYear academicYear = AcademicYear.builder()
            .schoolId(schoolId)
            .yearName(request.getYearName())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .isCurrent(request.getIsCurrent() != null ? request.getIsCurrent() : false)
            .isActive(true)
            .build();
        
        academicYear = academicYearRepository.save(academicYear);
        
        log.info("<== Academic year created successfully: {} (ID: {})", academicYear.getYearName(), academicYear.getId());
        
        return ApiResponse.success("Academic year created successfully", mapToAcademicYearResponse(academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<AcademicYearResponse> getAcademicYearById(Long yearId) {
        log.info("==> Fetching academic year by ID: {}", yearId);
        
        AcademicYear academicYear = academicYearRepository.findById(yearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", yearId.toString()));
        
        log.info("<== Academic year retrieved: {}", academicYear.getYearName());
        
        return ApiResponse.success("Academic year retrieved successfully", mapToAcademicYearResponse(academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<AcademicYearResponse> getCurrentAcademicYear() {
        log.info("==> Fetching current academic year");
        
        Long schoolId = TenantContext.getTenantId();
        
        AcademicYear academicYear = academicYearRepository.findBySchoolIdAndIsCurrentTrue(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("No current academic year found"));
        
        log.info("<== Current academic year: {}", academicYear.getYearName());
        
        return ApiResponse.success("Current academic year retrieved successfully", mapToAcademicYearResponse(academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AcademicYearResponse>> getAllAcademicYears() {
        log.info("==> Fetching all academic years");
        
        Long schoolId = TenantContext.getTenantId();
        
        List<AcademicYear> academicYears = academicYearRepository.findBySchoolIdOrderByStartDateDesc(schoolId);
        
        log.debug("Found {} academic years", academicYears.size());
        
        List<AcademicYearResponse> responses = academicYears.stream()
            .map(this::mapToAcademicYearResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} academic years", responses.size());
        
        return ApiResponse.success("Academic years retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<AcademicYearResponse> updateAcademicYear(Long yearId, CreateAcademicYearRequest request) {
        log.info("==> Updating academic year: {}", yearId);
        
        AcademicYear academicYear = academicYearRepository.findById(yearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", yearId.toString()));
        
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidRequestException("End date must be after start date");
        }
        
        academicYear.setYearName(request.getYearName());
        academicYear.setStartDate(request.getStartDate());
        academicYear.setEndDate(request.getEndDate());
        
        academicYear = academicYearRepository.save(academicYear);
        
        log.info("<== Academic year updated successfully: {}", academicYear.getYearName());
        
        return ApiResponse.success("Academic year updated successfully", mapToAcademicYearResponse(academicYear));
    }
    
    @Override
    public ApiResponse<Void> setCurrentAcademicYear(Long yearId) {
        log.info("==> Setting current academic year: {}", yearId);
        
        Long schoolId = TenantContext.getTenantId();
        
        AcademicYear academicYear = academicYearRepository.findById(yearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", yearId.toString()));
        
        // Unmark all current years
        academicYearRepository.unmarkAllCurrentYears(schoolId);
        
        // Mark this year as current
        academicYear.setIsCurrent(true);
        academicYearRepository.save(academicYear);
        
        log.info("<== Current academic year set: {}", academicYear.getYearName());
        
        return ApiResponse.success("Current academic year set successfully");
    }
    
    @Override
    public ApiResponse<Void> deleteAcademicYear(Long yearId) {
        log.info("==> Deleting academic year: {}", yearId);
        
        AcademicYear academicYear = academicYearRepository.findById(yearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", yearId.toString()));
        
        if (academicYear.getIsCurrent()) {
            throw new InvalidRequestException("Cannot delete current academic year");
        }
        
        // Soft delete
        academicYear.setIsActive(false);
        academicYearRepository.save(academicYear);
        
        log.info("<== Academic year deleted: {}", academicYear.getYearName());
        
        return ApiResponse.success("Academic year deleted successfully");
    }
    
    @Override
    public ApiResponse<TermResponse> createTerm(CreateTermRequest request) {
        log.info("==> Creating term: {}", request.getTermName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate academic year exists
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));
        
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new InvalidRequestException("End date must be after start date");
        }
        
        // Validate dates are within academic year
        if (request.getStartDate().isBefore(academicYear.getStartDate()) || 
            request.getEndDate().isAfter(academicYear.getEndDate())) {
            throw new InvalidRequestException("Term dates must be within academic year dates");
        }
        
        // Check if term number already exists
        if (termRepository.existsBySchoolIdAndAcademicYearIdAndTermNumber(
                schoolId, request.getAcademicYearId(), request.getTermNumber())) {
            throw new DuplicateResourceException("Term", "term number", request.getTermNumber().toString());
        }
        
        Term term = Term.builder()
            .schoolId(schoolId)
            .academicYearId(request.getAcademicYearId())
            .termName(request.getTermName())
            .termNumber(request.getTermNumber())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .isCurrent(false)
            .isActive(true)
            .build();
        
        term = termRepository.save(term);
        
        log.info("<== Term created successfully: {} (ID: {})", term.getTermName(), term.getId());
        
        return ApiResponse.success("Term created successfully", mapToTermResponse(term, academicYear.getYearName()));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<TermResponse>> getTermsByAcademicYear(Long academicYearId) {
        log.info("==> Fetching terms for academic year: {}", academicYearId);
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Term> terms = termRepository.findByAcademicYearIdOrderByTermNumber(academicYearId);
        
        log.debug("Found {} terms", terms.size());
        
        List<TermResponse> responses = terms.stream()
            .map(term -> mapToTermResponse(term, academicYear.getYearName()))
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} terms", responses.size());
        
        return ApiResponse.success("Terms retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<TermResponse> getCurrentTerm() {
        log.info("==> Fetching current term");
        
        Long schoolId = TenantContext.getTenantId();
        
        Term term = termRepository.findBySchoolIdAndIsCurrentTrue(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("No current term found"));
        
        AcademicYear academicYear = academicYearRepository.findById(term.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", term.getAcademicYearId().toString()));
        
        log.info("<== Current term: {}", term.getTermName());
        
        return ApiResponse.success("Current term retrieved successfully", mapToTermResponse(term, academicYear.getYearName()));
    }
    
    @Override
    public ApiResponse<Void> setCurrentTerm(Long termId) {
        log.info("==> Setting current term: {}", termId);
        
        Long schoolId = TenantContext.getTenantId();
        
        Term term = termRepository.findById(termId)
            .orElseThrow(() -> new ResourceNotFoundException("Term", termId.toString()));
        
        // Unmark all current terms
        termRepository.unmarkAllCurrentTerms(schoolId);
        
        // Mark this term as current
        term.setIsCurrent(true);
        termRepository.save(term);
        
        log.info("<== Current term set: {}", term.getTermName());
        
        return ApiResponse.success("Current term set successfully");
    }
    
    private AcademicYearResponse mapToAcademicYearResponse(AcademicYear academicYear) {
        List<Term> terms = termRepository.findByAcademicYearIdOrderByTermNumber(academicYear.getId());
        
        List<TermResponse> termResponses = terms.stream()
            .map(term -> mapToTermResponse(term, academicYear.getYearName()))
            .collect(Collectors.toList());
        
        return AcademicYearResponse.builder()
            .id(academicYear.getId())
            .yearName(academicYear.getYearName())
            .startDate(academicYear.getStartDate())
            .endDate(academicYear.getEndDate())
            .isCurrent(academicYear.getIsCurrent())
            .isActive(academicYear.getIsActive())
            .terms(termResponses)
            .createdAt(academicYear.getCreatedAt())
            .build();
    }
    
    private TermResponse mapToTermResponse(Term term, String academicYearName) {
        return TermResponse.builder()
            .id(term.getId())
            .termName(term.getTermName())
            .termNumber(term.getTermNumber())
            .startDate(term.getStartDate())
            .endDate(term.getEndDate())
            .isCurrent(term.getIsCurrent())
            .academicYearId(term.getAcademicYearId())
            .academicYearName(academicYearName)
            .build();
    }
}