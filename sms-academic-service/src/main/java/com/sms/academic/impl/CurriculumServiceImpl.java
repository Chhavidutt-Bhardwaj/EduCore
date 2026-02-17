// File: sms-academic-service/src/main/java/com/sms/academic/impl/CurriculumServiceImpl.java
package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.CreateCurriculumRequest;
import com.sms.academic.dto.request.UpdateCurriculumRequest;
import com.sms.academic.dto.response.CurriculumProgressResponse;
import com.sms.academic.dto.response.CurriculumResponse;
import com.sms.academic.entity.*;
import com.sms.academic.repository.*;
import com.sms.academic.service.CurriculumService;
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
public class CurriculumServiceImpl implements CurriculumService {
    
    private final CurriculumRepository curriculumRepository;
    private final GradeSubjectRepository gradeSubjectRepository;
    private final SectionRepository sectionRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    
    @Override
    public ApiResponse<CurriculumResponse> createCurriculumItem(CreateCurriculumRequest request) {
        log.info("==> Creating curriculum item: {}", request.getChapterName());
        
        Long schoolId = TenantContext.getTenantId();
        
        // Validate grade subject
        GradeSubject gradeSubject = gradeSubjectRepository.findById(request.getGradeSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade subject", request.getGradeSubjectId().toString()));
        
        // Validate academic year
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", request.getAcademicYearId().toString()));
        
        // Validate term if provided
        Term term = null;
        if (request.getTermId() != null) {
            term = termRepository.findById(request.getTermId())
                .orElseThrow(() -> new ResourceNotFoundException("Term", request.getTermId().toString()));
        }
        
        Curriculum curriculum = Curriculum.builder()
            .schoolId(schoolId)
            .gradeSubjectId(request.getGradeSubjectId())
            .academicYearId(request.getAcademicYearId())
            .termId(request.getTermId())
            .chapterName(request.getChapterName())
            .chapterNumber(request.getChapterNumber())
            .description(request.getDescription())
            .learningObjectives(request.getLearningObjectives())
            .teachingHours(request.getTeachingHours())
            .sequenceOrder(request.getSequenceOrder())
            .isCompleted(false)
            .build();
        
        curriculum = curriculumRepository.save(curriculum);
        
        log.info("<== Curriculum item created: {} (ID: {})", curriculum.getChapterName(), curriculum.getId());
        
        return ApiResponse.success("Curriculum item created successfully", 
            mapToCurriculumResponse(curriculum, gradeSubject, academicYear, term));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<CurriculumResponse>> getGradeSubjectCurriculum(Long gradeSubjectId, Long academicYearId) {
        log.info("==> Fetching curriculum for grade subject: {}, academic year: {}", gradeSubjectId, academicYearId);
        
        GradeSubject gradeSubject = gradeSubjectRepository.findById(gradeSubjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade subject", gradeSubjectId.toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Curriculum> curriculumList = curriculumRepository
            .findByGradeSubjectIdAndAcademicYearIdOrderBySequenceOrder(gradeSubjectId, academicYearId);
        
        log.debug("Found {} curriculum items", curriculumList.size());
        
        List<CurriculumResponse> responses = curriculumList.stream()
            .map(curriculum -> {
                Term term = curriculum.getTermId() != null ? 
                    termRepository.findById(curriculum.getTermId()).orElse(null) : null;
                return mapToCurriculumResponse(curriculum, gradeSubject, academicYear, term);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} curriculum items", responses.size());
        
        return ApiResponse.success("Curriculum retrieved successfully", responses);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<CurriculumResponse>> getSectionCurriculum(Long sectionId, Long subjectId, Long academicYearId) {
        log.info("==> Fetching curriculum for section: {}, subject: {}", sectionId, subjectId);
        
        // Get section
        Section section = sectionRepository.findById(sectionId)
            .orElseThrow(() -> new ResourceNotFoundException("Section", sectionId.toString()));
        
        // Find grade subject
        List<GradeSubject> gradeSubjects = gradeSubjectRepository
            .findByGradeIdAndAcademicYearId(section.getGradeId(), academicYearId);
        
        GradeSubject gradeSubject = gradeSubjects.stream()
            .filter(gs -> gs.getSubjectId().equals(subjectId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Subject not assigned to this grade"));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Curriculum> curriculumList = curriculumRepository
            .findByGradeSubjectIdAndAcademicYearIdOrderBySequenceOrder(gradeSubject.getId(), academicYearId);
        
        List<CurriculumResponse> responses = curriculumList.stream()
            .map(curriculum -> {
                Term term = curriculum.getTermId() != null ? 
                    termRepository.findById(curriculum.getTermId()).orElse(null) : null;
                return mapToCurriculumResponse(curriculum, gradeSubject, academicYear, term);
            })
            .collect(Collectors.toList());
        
        log.info("<== Retrieved {} curriculum items for section", responses.size());
        
        return ApiResponse.success("Section curriculum retrieved successfully", responses);
    }
    
    @Override
    public ApiResponse<CurriculumResponse> updateCurriculumItem(Long curriculumId, UpdateCurriculumRequest request) {
        log.info("==> Updating curriculum item: {}", curriculumId);
        
        Curriculum curriculum = curriculumRepository.findById(curriculumId)
            .orElseThrow(() -> new ResourceNotFoundException("Curriculum", curriculumId.toString()));
        
        if (request.getChapterName() != null) {
            curriculum.setChapterName(request.getChapterName());
        }
        if (request.getDescription() != null) {
            curriculum.setDescription(request.getDescription());
        }
        if (request.getLearningObjectives() != null) {
            curriculum.setLearningObjectives(request.getLearningObjectives());
        }
        if (request.getTeachingHours() != null) {
            curriculum.setTeachingHours(request.getTeachingHours());
        }
        if (request.getSequenceOrder() != null) {
            curriculum.setSequenceOrder(request.getSequenceOrder());
        }
        if (request.getIsCompleted() != null) {
            curriculum.setIsCompleted(request.getIsCompleted());
        }
        
        curriculum = curriculumRepository.save(curriculum);
        
        GradeSubject gradeSubject = gradeSubjectRepository.findById(curriculum.getGradeSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade subject", curriculum.getGradeSubjectId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(curriculum.getAcademicYearId())
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", curriculum.getAcademicYearId().toString()));
        
        Term term = curriculum.getTermId() != null ? 
            termRepository.findById(curriculum.getTermId()).orElse(null) : null;
        
        log.info("<== Curriculum item updated: {}", curriculum.getChapterName());
        
        return ApiResponse.success("Curriculum item updated successfully", 
            mapToCurriculumResponse(curriculum, gradeSubject, academicYear, term));
    }
    
    @Override
    public ApiResponse<Void> markCurriculumComplete(Long curriculumId) {
        log.info("==> Marking curriculum item complete: {}", curriculumId);
        
        Curriculum curriculum = curriculumRepository.findById(curriculumId)
            .orElseThrow(() -> new ResourceNotFoundException("Curriculum", curriculumId.toString()));
        
        curriculum.setIsCompleted(true);
        curriculumRepository.save(curriculum);
        
        log.info("<== Curriculum item marked complete");
        
        return ApiResponse.success("Curriculum item marked as complete");
    }
    
    @Override
    public ApiResponse<Void> deleteCurriculumItem(Long curriculumId) {
        log.info("==> Deleting curriculum item: {}", curriculumId);
        
        Curriculum curriculum = curriculumRepository.findById(curriculumId)
            .orElseThrow(() -> new ResourceNotFoundException("Curriculum", curriculumId.toString()));
        
        curriculumRepository.delete(curriculum);
        
        log.info("<== Curriculum item deleted");
        
        return ApiResponse.success("Curriculum item deleted successfully");
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<CurriculumProgressResponse> getCurriculumProgress(Long gradeSubjectId, Long academicYearId) {
        log.info("==> Generating curriculum progress for grade subject: {}", gradeSubjectId);
        
        GradeSubject gradeSubject = gradeSubjectRepository.findById(gradeSubjectId)
            .orElseThrow(() -> new ResourceNotFoundException("Grade subject", gradeSubjectId.toString()));
        
        Subject subject = subjectRepository.findById(gradeSubject.getSubjectId())
            .orElseThrow(() -> new ResourceNotFoundException("Subject", gradeSubject.getSubjectId().toString()));
        
        Grade grade = gradeRepository.findById(gradeSubject.getGradeId())
            .orElseThrow(() -> new ResourceNotFoundException("Grade", gradeSubject.getGradeId().toString()));
        
        AcademicYear academicYear = academicYearRepository.findById(academicYearId)
            .orElseThrow(() -> new ResourceNotFoundException("Academic year", academicYearId.toString()));
        
        List<Curriculum> curriculumList = curriculumRepository
            .findByGradeSubjectIdAndAcademicYearIdOrderBySequenceOrder(gradeSubjectId, academicYearId);
        
        long totalChapters = curriculumList.size();
        long completedChapters = curriculumList.stream()
            .filter(Curriculum::getIsCompleted)
            .count();
        long pendingChapters = totalChapters - completedChapters;
        
        double completionPercentage = totalChapters > 0 ? 
            (double) completedChapters / totalChapters * 100 : 0.0;
        
        int totalTeachingHours = curriculumList.stream()
            .mapToInt(c -> c.getTeachingHours() != null ? c.getTeachingHours() : 0)
            .sum();
        
        int hoursCompleted = curriculumList.stream()
            .filter(Curriculum::getIsCompleted)
            .mapToInt(c -> c.getTeachingHours() != null ? c.getTeachingHours() : 0)
            .sum();
        
        List<CurriculumResponse> curriculumResponses = curriculumList.stream()
            .map(curriculum -> {
                Term term = curriculum.getTermId() != null ? 
                    termRepository.findById(curriculum.getTermId()).orElse(null) : null;
                return mapToCurriculumResponse(curriculum, gradeSubject, academicYear, term);
            })
            .collect(Collectors.toList());
        
        CurriculumProgressResponse response = CurriculumProgressResponse.builder()
            .subjectName(subject.getSubjectName())
            .sectionName(grade.getGradeName()) // Using grade name as section context
            .totalChapters((int) totalChapters)
            .completedChapters((int) completedChapters)
            .pendingChapters((int) pendingChapters)
            .completionPercentage(completionPercentage)
            .totalTeachingHours(totalTeachingHours)
            .hoursCompleted(hoursCompleted)
            .curriculum(curriculumResponses)
            .build();
        
        log.info("<== Curriculum progress generated: {}% complete", completionPercentage);
        
        return ApiResponse.success("Curriculum progress retrieved successfully", response);
    }
    
    private CurriculumResponse mapToCurriculumResponse(Curriculum curriculum, 
                                                        GradeSubject gradeSubject,
                                                        AcademicYear academicYear,
                                                        Term term) {
        Subject subject = subjectRepository.findById(gradeSubject.getSubjectId()).orElse(null);
        Grade grade = gradeRepository.findById(gradeSubject.getGradeId()).orElse(null);
        
        return CurriculumResponse.builder()
            .id(curriculum.getId())
            .subjectName(subject != null ? subject.getSubjectName() : null)
            .gradeName(grade != null ? grade.getGradeName() : null)
            .academicYear(academicYear.getYearName())
            .termName(term != null ? term.getTermName() : null)
            .chapterName(curriculum.getChapterName())
            .chapterNumber(curriculum.getChapterNumber())
            .description(curriculum.getDescription())
            .learningObjectives(curriculum.getLearningObjectives())
            .teachingHours(curriculum.getTeachingHours())
            .sequenceOrder(curriculum.getSequenceOrder())
            .isCompleted(curriculum.getIsCompleted())
            .build();
    }
}