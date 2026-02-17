package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.AssignSubjectToGradeRequest;
import com.sms.academic.dto.request.AssignSubjectToSectionRequest;
import com.sms.academic.dto.request.CreateSubjectRequest;
import com.sms.academic.dto.response.GradeSubjectResponse;
import com.sms.academic.dto.response.SectionSubjectResponse;
import com.sms.academic.dto.response.SubjectResponse;
import com.sms.academic.model.*;
import com.sms.academic.enums.SubjectType;
import com.sms.academic.repository.*;
import com.sms.academic.service.SubjectService;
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
public class SubjectServiceImpl implements SubjectService {
    
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final GradeSubjectRepository gradeSubjectRepository;
    private final SectionRepository sectionRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    
    @Override
    public ApiResponse<SubjectResponse> createSubject(CreateSubjectRequest request) {
        log.info("==> Creating subject: {}", request.getSubjectName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Check if subject code already exists
        if (subjectRepository.existsBySchoolIdAndSubjectCode(schoolId, request.getSubjectCode())) {
            log.warn("Subject code already exists: {}", request.getSubjectCode());
            throw new DuplicateResourceException("Subject", "subject code", request.getSubjectCode());
        }
        
        Subject subject = Subject.builder()
            .schoolId(schoolId)
            .subjectName(request.getSubjectName())
            .subjectCode(request.getSubjectCode())
            .subjectType(SubjectType.valueOf(request.getSubjectType()))
            .description(request.getDescription())
            .isActive(true)
            .build();
        
        subject = subjectRepository.save(subject);
        
        log.info("<== Subject created successfully: {} (ID: {})", subject.getSubjectName(), subject.getId());
        
        return ApiResponse.success("Subject created successfully", mapToSubjectResponse(subject));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<SubjectResponse> getSubjectById(Long subjectId) {
        log.info("==> Fetching subject by ID: {}", subjectId);
        
        Subject subject = subjectRepository.findById(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Subject", subjectId.toString()));
        
        log.info("<== Subject retrieved: {}", subject.getSubjectName());
        
        return ApiResponse.success("Subject retrieved successfully", mapToSubjectResponse(subject));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SubjectResponse>> getAllSubjects() {
        log.info("==> Fetching all subjects");
        
        Long schoolId = TenantContext.getTenantId();
        
        List<Subject> subjects = subjectRepository.findBySchoolIdAndIsActiveTrueOrderBySubjectName(schoolId);
        
        log.debug("Found {} subjects", subjects.size());
        
        List<SubjectResponse> responses = subjects.stream()
            .map(this::mapToSubjectResponse)
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} subjects", responses.size());
        
        return ApiResponse.success("Subjects retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<SubjectResponse> updateSubject(Long subjectId, CreateSubjectRequest request) {
        log.info("==> Updating subject: {}", subjectId);
        
        Subject subject = subjectRepository.findById(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Subject", subjectId.toString()));
        
        subject.setSubjectName(request.getSubjectName());
        subject.setSubjectCode(request.getSubjectCode());
        subject.setSubjectType(SubjectType.valueOf(request.getSubjectType()));
        subject.setDescription(request.getDescription());
        
        subject = subjectRepository.save(subject);
        
        log.info("<== Subject updated successfully: {}", subject.getSubjectName());
        
        return ApiResponse.success("Subject updated successfully", mapToSubjectResponse(subject));
    }
    
    @Override
    public ApiResponse<Void> deleteSubject(Long subjectId) {
        log.info("==> Deleting subject: {}", subjectId);
        
        Subject subject = subjectRepository.findById(subjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Subject", subjectId.toString()));
        
        // Soft delete
        subject.setIsActive(false);
        subjectRepository.save(subject);
        
        log.info("<== Subject deleted: {}", subject.getSubjectName());
        
        return ApiResponse.success("Subject deleted successfully");
    }
    
    @Override
    public ApiResponse<GradeSubjectResponse> assignSubjectToGrade(AssignSubjectToGradeRequest request) {
        log.info("==> Assigning subject {} to grade {}", request.getSubjectId(), request.getGradeId());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate grade exists
        Grade grade = gradeRepository.findById(request.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", request.getGradeId().toString()));
        
        // Validate subject exists
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Subject", request.getSubjectId().toString()));
        
        // Validate academic year exists
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));
        
        // Check if already assigned
        if (gradeSubjectRepository.existsBySchoolIdAndGradeIdAndSubjectIdAndAcademicYearId(
                schoolId, request.getGradeId(), request.getSubjectId(), request.getAcademicYearId())) {
            throw new DuplicateResourceException("Subject already assigned to this grade for this academic year");
        }
        
        GradeSubject gradeSubject = GradeSubject.builder()
            .schoolId(schoolId)
            .gradeId(request.getGradeId())
            .subjectId(request.getSubjectId())
            .academicYearId(request.getAcademicYearId())
            .isMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : true)
            .creditHours(request.getCreditHours())
            .totalMarks(request.getTotalMarks() != null ? request.getTotalMarks() : 100)
            .passingMarks(request.getPassingMarks() != null ? request.getPassingMarks() : 40)
            .build();
        
        gradeSubject = gradeSubjectRepository.save(gradeSubject);
        
        log.info("<== Subject assigned to grade successfully");
        
        return ApiResponse.success("Subject assigned to grade successfully", 
            mapToGradeSubjectResponse(gradeSubject, grade, subject, academicYear));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<GradeSubjectResponse>> getGradeSubjects(Long gradeId, Long academicYearId) {
        log.info("==> Fetching subjects for grade: {}, academicYear: {}", gradeId, academicYearId);
        
        Grade grade = gradeRepository.findById(gradeId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<GradeSubject> gradeSubjects = gradeSubjectRepository.findByGradeIdAndAcademicYearId(
            gradeId, academicYearId);
        
        log.debug("Found {} grade subjects", gradeSubjects.size());
        
        List<GradeSubjectResponse> responses = gradeSubjects.stream()
            .map(gs -> {
                Subject subject = subjectRepository.findById(gs.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", gs.getSubjectId().toString()));
                return mapToGradeSubjectResponse(gs, grade, subject, academicYear);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} grade subjects", responses.size());
        
        return ApiResponse.success("Grade subjects retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<Void> removeSubjectFromGrade(Long gradeSubjectId) {
        log.info("==> Removing subject from grade: {}", gradeSubjectId);
        
        GradeSubject gradeSubject = gradeSubjectRepository.findById(gradeSubjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade subject", gradeSubjectId.toString()));
        
        gradeSubjectRepository.delete(gradeSubject);
        
        log.info("<== Subject removed from grade successfully");
        
        return ApiResponse.success("Subject removed from grade successfully");
    }
    
    @Override
    public ApiResponse<SectionSubjectResponse> assignSubjectToSection(AssignSubjectToSectionRequest request) {
        log.info("==> Assigning subject {} to section {}", request.getSubjectId(), request.getSectionId());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate section exists
        Section section = sectionRepository.findById(request.getSectionId())
            .orElseThrow(() -> new ResourceNotFoundException("Section", request.getSectionId().toString()));
        
        // Validate subject exists
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Subject", request.getSubjectId().toString()));
        
        // Validate academic year exists
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));
        
        // TODO: Validate teacher exists by calling user service
        
        // Check if already assigned
        if (sectionSubjectRepository.existsBySectionIdAndSubjectIdAndAcademicYearId(
                request.getSectionId(), request.getSubjectId(), request.getAcademicYearId())) {
            throw new DuplicateResourceException("Subject already assigned to this section for this academic year");
        }
        
        SectionSubject sectionSubject = SectionSubject.builder()
            .schoolId(schoolId)
            .sectionId(request.getSectionId())
            .subjectId(request.getSubjectId())
            .teacherId(request.getTeacherId())
            .academicYearId(request.getAcademicYearId())
            .termId(request.getTermId())
            .periodsPerWeek(request.getPeriodsPerWeek())
            .isActive(true)
            .build();
        
        sectionSubject = sectionSubjectRepository.save(sectionSubject);
        
        log.info("<== Subject assigned to section successfully");
        
        Grade grade = gradeRepository.findById(section.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));
        
        String termName = null;
        if (request.getTermId() != null) {
            Term term = termRepository.findById(request.getTermId())
                .orElseThrow(() -> new ResourceNotFoundException("Term", request.getTermId().toString()));
            termName = term.getTermName();
        }
        
        return ApiResponse.success("Subject assigned to section successfully", 
            mapToSectionSubjectResponse(sectionSubject, section, subject, grade, academicYear, termName));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SectionSubjectResponse>> getSectionSubjects(Long sectionId) {
        log.info("==> Fetching subjects for section: {}", sectionId);
        
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        Grade grade = gradeRepository.findById(section.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(section.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", section.getAcademicYearId().toString()));
        
        List<SectionSubject> sectionSubjects = sectionSubjectRepository.findBySectionIdAndIsActiveTrue(sectionId);
        
        log.debug("Found {} section subjects", sectionSubjects.size());
        
        List<SectionSubjectResponse> responses = sectionSubjects.stream()
            .map(ss -> {
                Subject subject = subjectRepository.findById(ss.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", ss.getSubjectId().toString()));
                
                String termName = null;
                if (ss.getTermId() != null) {
                    Term term = termRepository.findById(ss.getTermId()).orElse(null);
                    if (term != null) termName = term.getTermName();
                }
                
                return mapToSectionSubjectResponse(ss, section, subject, grade, academicYear, termName);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} section subjects", responses.size());
        
        return ApiResponse.success("Section subjects retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<Void> updateSectionSubjectTeacher(Long sectionSubjectId, Long teacherId) {
        log.info("==> Updating teacher for section subject: {}", sectionSubjectId);
        
        SectionSubject sectionSubject = sectionSubjectRepository.findById(sectionSubjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Section subject", sectionSubjectId.toString()));
        
        // TODO: Validate teacher exists by calling user service
        
        sectionSubject.setTeacherId(teacherId);
        sectionSubjectRepository.save(sectionSubject);
        
        log.info("<== Teacher updated for section subject successfully");
        
        return ApiResponse.success("Teacher updated successfully");
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<SectionSubjectResponse>> getTeacherSubjects(Long teacherId) {
        log.info("==> Fetching subjects for teacher: {}", teacherId);
        
        Long schoolId = TenantContext.getTenantId();
        
        // Get current academic year
        AcademicYear academicYear = academicYearRepository.findBySchoolIdAndIsCurrentTrue(schoolId)
            .orElseThrow(() -> new ResourceNotFoundException("No current academic year found"));
        
        List<SectionSubject> sectionSubjects = sectionSubjectRepository
            .findByTeacherIdAndAcademicYearIdAndIsActiveTrue(teacherId, academicYear.getId());
        
        log.debug("Found {} subjects for teacher", sectionSubjects.size());
        
        List<SectionSubjectResponse> responses = sectionSubjects.stream()
            .map(ss -> {
                Section section = sectionRepository.findById(ss.getSectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Section", ss.getSectionId().toString()));
                
                Subject subject = subjectRepository.findById(ss.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject", ss.getSubjectId().toString()));
                
                Grade grade = gradeRepository.findById(section.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Grade", section.getGradeId().toString()));
                
                String termName = null;
                if (ss.getTermId() != null) {
                    Term term = termRepository.findById(ss.getTermId()).orElse(null);
                    if (term != null) termName = term.getTermName();
                }
                
                return mapToSectionSubjectResponse(ss, section, subject, grade, academicYear, termName);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} subjects for teacher", responses.size());
        
        return ApiResponse.success("Teacher subjects retrieved successfully", responses);
    }
    
    private SubjectResponse mapToSubjectResponse(Subject subject) {
        return SubjectResponse.builder()
            .id(subject.getId())
            .subjectName(subject.getSubjectName())
            .subjectCode(subject.getSubjectCode())
            .subjectType(subject.getSubjectType().name())
            .description(subject.getDescription())
            .isActive(subject.getIsActive())
            .build();
    }
    
    private GradeSubjectResponse mapToGradeSubjectResponse(GradeSubject gradeSubject, 
                                                           Grade grade, 
                                                           Subject subject, 
                                                           AcademicYear academicYear) {
        return GradeSubjectResponse.builder()
            .id(gradeSubject.getId())
            .gradeName(grade.getGradeName())
            .subjectName(subject.getSubjectName())
            .academicYear(academicYear.getYearName())
            .isMandatory(gradeSubject.getIsMandatory())
            .creditHours(gradeSubject.getCreditHours())
            .totalMarks(gradeSubject.getTotalMarks())
            .passingMarks(gradeSubject.getPassingMarks())
            .build();
    }
    
    private SectionSubjectResponse mapToSectionSubjectResponse(SectionSubject sectionSubject,
                                                               Section section,
                                                               Subject subject,
                                                               Grade grade,
                                                               AcademicYear academicYear,
                                                               String termName) {
        return SectionSubjectResponse.builder()
            .id(sectionSubject.getId())
            .sectionName(section.getSectionName())
            .gradeName(grade.getGradeName())
            .subjectName(subject.getSubjectName())
            .teacherName(null) // TODO: Fetch from user service
            .teacherId(sectionSubject.getTeacherId())
            .periodsPerWeek(sectionSubject.getPeriodsPerWeek())
            .academicYear(academicYear.getYearName())
            .termName(termName)
            .build();
    }
}