package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.CreateSectionRequest;
import com.sms.academic.dto.request.UpdateSectionRequest;
import com.sms.academic.dto.response.SectionResponse;
import com.sms.academic.model.AcademicYear;
import com.sms.academic.model.Grade;
import com.sms.academic.model.Section;
import com.sms.academic.repository.AcademicYearRepository;
import com.sms.academic.repository.GradeRepository;
import com.sms.academic.repository.SectionRepository;
import com.sms.academic.service.SectionService;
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
public class SectionServiceImpl implements SectionService {
    
    private final SectionRepository sectionRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearRepository academicYearRepository;
    
    @Override
    public ApiResponse<SectionResponse> createSection(CreateSectionRequest request) {
        log.info("==> Creating section: {}", request.getSectionName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate grade exists
        Grade grade = gradeRepository.findById(request.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", request.getGradeId().toString()));
        
        // Validate academic year exists
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));
        
        // Check if section code already exists
        if (sectionRepository.existsBySchoolIdAndGradeIdAndAcademicYearIdAndSectionCode(
                schoolId, request.getGradeId(), request.getAcademicYearId(), request.getSectionCode())) {
            log.warn("Section code already exists: {}", request.getSectionCode());
            throw new DuplicateResourceException("Section", "section code", request.getSectionCode());
        }
        
        Section section = Section.builder()
            .schoolId(schoolId)
            .gradeId(request.getGradeId())
            .academicYearId(request.getAcademicYearId())
            .sectionName(request.getSectionName())
            .sectionCode(request.getSectionCode())
            .maxStudents(request.getMaxStudents() != null ? request.getMaxStudents() : 40)
            .currentStrength(0)
            .classTeacherId(request.getClassTeacherId())
            .roomNumber(request.getRoomNumber())
            .isActive(true)
            .build();
        
        section = sectionRepository.save(section);
        
        log.info("<== Section created successfully: {} (ID: {})", section.getSectionName(), section.getId());
        
        return ApiResponse.success("Section created successfully", mapToSectionResponse(section, grade, academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SectionResponse> getSectionById(Long sectionId) {
        log.info("==> Fetching section by ID: {}", sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        Grade grade = gradeRepository.findById(section.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(section.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", section.getAcademicYearId().toString()));
        
        log.info("<== Section retrieved: {}", section.getSectionName());
        
        return ApiResponse.success("Section retrieved successfully", mapToSectionResponse(section, grade, academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SectionResponse>> getSectionsByGrade(Long gradeId, Long academicYearId) {
        log.info("==> Fetching sections for grade: {}, academicYear: {}", gradeId, academicYearId);
        
        Long schoolId = TenantContext.getTenantId();
        
        Grade grade = gradeRepository.findById(gradeId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Section> sections = sectionRepository.findBySchoolIdAndGradeIdAndAcademicYearId(
            schoolId, gradeId, academicYearId);
        
        log.debug("Found {} sections", sections.size());
        
        List<SectionResponse> responses = sections.stream()
            .map(section -> mapToSectionResponse(section, grade, academicYear))
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} sections", responses.size());
        
        return ApiResponse.success("Sections retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SectionResponse>> getAllSections(Long academicYearId) {
        log.info("==> Fetching all sections for academicYear: {}", academicYearId);
        
        Long schoolId = TenantContext.getTenantId();
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Section> sections = sectionRepository.findBySchoolIdAndAcademicYearIdAndIsActiveTrue(
            schoolId, academicYearId);
        
        log.debug("Found {} sections", sections.size());
        
        List<SectionResponse> responses = sections.stream()
            .map(section -> {
                Grade grade = gradeRepository.findById(section.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));
                return mapToSectionResponse(section, grade, academicYear);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} sections", responses.size());
        
        return ApiResponse.success("Sections retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<SectionResponse> updateSection(Long sectionId, UpdateSectionRequest request) {
        log.info("==> Updating section: {}", sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        if (request.getSectionName() != null) {
            section.setSectionName(request.getSectionName());
        }
        if (request.getMaxStudents() != null) {
            section.setMaxStudents(request.getMaxStudents());
        }
        if (request.getClassTeacherId() != null) {
            section.setClassTeacherId(request.getClassTeacherId());
        }
        if (request.getRoomNumber() != null) {
            section.setRoomNumber(request.getRoomNumber());
        }
        
        section = sectionRepository.save(section);

        Section finalSection = section;
        Grade grade = gradeRepository.findById(section.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", finalSection.getGradeId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(section.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", finalSection.getAcademicYearId().toString()));
        
        log.info("<== Section updated successfully: {}", section.getSectionName());
        
        return ApiResponse.success("Section updated successfully", mapToSectionResponse(section, grade, academicYear));
    }
    
    @Override
    public ApiResponse<Void> deleteSection(Long sectionId) {
        log.info("==> Deleting section: {}", sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        // Soft delete
        section.setIsActive(false);
        sectionRepository.save(section);
        
        log.info("<== Section deleted: {}", section.getSectionName());
        
        return ApiResponse.success("Section deleted successfully");
    }
    
    @Override
    public ApiResponse<Void> assignClassTeacher(Long sectionId, Long teacherId) {
        log.info("==> Assigning class teacher: {} to section: {}", teacherId, sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        // TODO: Validate teacher exists by calling user service
        
        section.setClassTeacherId(teacherId);
        sectionRepository.save(section);
        
        log.info("<== Class teacher assigned successfully");
        
        return ApiResponse.success("Class teacher assigned successfully");
    }
    
    private SectionResponse mapToSectionResponse(Section section, Grade grade, AcademicYear academicYear) {
        return SectionResponse.builder()
            .id(section.getId())
            .gradeName(grade.getGradeName())
            .sectionName(section.getSectionName())
            .sectionCode(section.getSectionCode())
            .maxStudents(section.getMaxStudents())
            .currentStrength(section.getCurrentStrength())
            .classTeacherName(null) // TODO: Fetch from user service
            .classTeacherId(section.getClassTeacherId())
            .roomNumber(section.getRoomNumber())
            .academicYear(academicYear.getYearName())
            .subjects(null) // TODO: Fetch subjects
            .isActive(section.getIsActive())
            .build();
    }
}