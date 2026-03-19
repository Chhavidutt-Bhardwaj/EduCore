package com.sms.academic.impl;

import com.sms.academic.config.TenantContext;
import com.sms.academic.dto.request.*;
import com.sms.academic.dto.response.AssignmentResponse;
import com.sms.academic.dto.response.AssignmentSubmissionResponse;
import com.sms.academic.model.*;
import com.sms.academic.enums.SubmissionStatus;
import com.sms.academic.repository.*;
import com.sms.academic.service.AssignmentService;
import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final SectionSubjectRepository sectionSubjectRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;

    @Override
    public ApiResponse<AssignmentResponse> createAssignment(CreateAssignmentRequest request) {
        log.info("==> Creating assignment: {}", request.getTitle());

        Long schoolId = TenantContext.getTenantId();

        // Validate section subject
        SectionSubject sectionSubject = sectionSubjectRepository.findById(request.getSectionSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Section subject", request.getSectionSubjectId().toString()));

        // Validate dates
        if (request.getDueDate().isBefore(request.getAssignmentDate())) {
            throw new InvalidRequestException("Due date must be after assignment date");
        }

        Assignment assignment = Assignment.builder()
                .schoolId(schoolId)
                .sectionSubjectId(request.getSectionSubjectId())
                .title(request.getTitle())
                .description(request.getDescription())
                .assignmentDate(request.getAssignmentDate())
                .dueDate(request.getDueDate())
                .maxMarks(request.getMaxMarks())
                .attachmentUrl(request.getAttachmentUrl())
                .isActive(true)
                .build();

        assignment = assignmentRepository.save(assignment);

        log.info("<== Assignment created: {} (ID: {})", assignment.getTitle(), assignment.getId());

        return ApiResponse.success("Assignment created successfully",
                mapToAssignmentResponse(assignment, sectionSubject));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<AssignmentResponse> getAssignmentById(Long assignmentId) {
        log.info("==> Fetching assignment by ID: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId.toString()));

        SectionSubject sectionSubject = sectionSubjectRepository.findById(assignment.getSectionSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Section subject", assignment.getSectionSubjectId().toString()));

        log.info("<== Assignment retrieved: {}", assignment.getTitle());

        return ApiResponse.success("Assignment retrieved successfully",
                mapToAssignmentResponse(assignment, sectionSubject));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AssignmentResponse>> getAssignmentsBySection(Long sectionId, Long subjectId, Pageable pageable) {
        log.info("==> Fetching assignments for section: {}, subject: {}", sectionId, subjectId);

        // Get section subjects for the section
        List<SectionSubject> sectionSubjects = sectionSubjectRepository.findBySectionIdAndIsActiveTrue(sectionId);

        // Filter by subject if provided
        if (subjectId != null) {
            sectionSubjects = sectionSubjects.stream()
                    .filter(ss -> ss.getSubjectId().equals(subjectId))
                    .collect(Collectors.toList());
        }

        if (sectionSubjects.isEmpty()) {
            return ApiResponse.success("No section subjects found", List.of());
        }

        // Get section subject IDs
        List<Long> sectionSubjectIds = sectionSubjects.stream()
                .map(SectionSubject::getId)
                .collect(Collectors.toList());

        // Fetch assignments
        List<Assignment> assignments = assignmentRepository
                .findBySectionSubjectIdInAndIsActiveTrueOrderByDueDateDesc(sectionSubjectIds, pageable);

        // Map to responses
        List<SectionSubject> finalSectionSubjects = sectionSubjects;

        List<AssignmentResponse> responses = assignments.stream()
                .map(assignment -> {
                    SectionSubject ss = finalSectionSubjects.stream()
                            .filter(s -> s.getId().equals(assignment.getSectionSubjectId()))
                            .findFirst()
                            .orElse(null);
                    return mapToAssignmentResponse(assignment, ss);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} assignments", responses.size());

        return ApiResponse.success("Assignments retrieved successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AssignmentResponse>> getTeacherAssignments(Long teacherId, Pageable pageable) {
        log.info("==> Fetching assignments for teacher: {}", teacherId);

        Long schoolId = TenantContext.getTenantId();

        // Get all section subjects taught by this teacher
        List<SectionSubject> teacherSectionSubjects = sectionSubjectRepository
                .findBySchoolIdAndTeacherIdAndIsActiveTrue(schoolId, teacherId);

        if (teacherSectionSubjects.isEmpty()) {
            return ApiResponse.success("No assignments found", List.of());
        }

        // Get section subject IDs
        List<Long> sectionSubjectIds = teacherSectionSubjects.stream()
                .map(SectionSubject::getId)
                .collect(Collectors.toList());

        // Fetch assignments
        List<Assignment> assignments = assignmentRepository
                .findBySectionSubjectIdInAndIsActiveTrueOrderByDueDateDesc(sectionSubjectIds, pageable);

        // Map to responses
        List<AssignmentResponse> responses = assignments.stream()
                .map(assignment -> {
                    SectionSubject ss = teacherSectionSubjects.stream()
                            .filter(s -> s.getId().equals(assignment.getSectionSubjectId()))
                            .findFirst()
                            .orElse(null);
                    return mapToAssignmentResponse(assignment, ss);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} assignments for teacher", responses.size());

        return ApiResponse.success("Teacher assignments retrieved successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AssignmentResponse>> getStudentAssignments(Long studentId, String status, Pageable pageable) {
        log.info("==> Fetching assignments for student: {}, status: {}", studentId, status);

        // TODO: In a real implementation, you would call student service to get student's current section
        // For now, returning empty list with a message
        log.warn("Student service integration not yet implemented");

        return ApiResponse.success("Student assignments retrieved successfully", List.of());
    }

    @Override
    public ApiResponse<AssignmentResponse> updateAssignment(Long assignmentId, UpdateAssignmentRequest request) {
        log.info("==> Updating assignment: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId.toString()));

        if (request.getTitle() != null) {
            assignment.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            assignment.setDescription(request.getDescription());
        }
        if (request.getDueDate() != null) {
            assignment.setDueDate(request.getDueDate());
        }
        if (request.getMaxMarks() != null) {
            assignment.setMaxMarks(request.getMaxMarks());
        }
        if (request.getAttachmentUrl() != null) {
            assignment.setAttachmentUrl(request.getAttachmentUrl());
        }

        assignment = assignmentRepository.save(assignment);

        Assignment finalAssignment = assignment;
        SectionSubject sectionSubject = sectionSubjectRepository.findById(assignment.getSectionSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Section subject", finalAssignment.getSectionSubjectId().toString()));

        log.info("<== Assignment updated: {}", assignment.getTitle());

        return ApiResponse.success("Assignment updated successfully",
                mapToAssignmentResponse(assignment, sectionSubject));
    }

    @Override
    public ApiResponse<Void> deleteAssignment(Long assignmentId) {
        log.info("==> Deleting assignment: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId.toString()));

        // Soft delete
        assignment.setIsActive(false);
        assignmentRepository.save(assignment);

        log.info("<== Assignment deleted: {}", assignment.getTitle());

        return ApiResponse.success("Assignment deleted successfully");
    }

    @Override
    public ApiResponse<AssignmentSubmissionResponse> submitAssignment(SubmitAssignmentRequest request) {
        log.info("==> Submitting assignment: {}, student: {}", request.getAssignmentId(), request.getStudentId());

        Long schoolId = TenantContext.getTenantId();

        // Validate assignment
        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", request.getAssignmentId().toString()));

        // Check if already submitted
        Optional<AssignmentSubmission> existingSubmission = submissionRepository
                .findByAssignmentIdAndStudentId(request.getAssignmentId(), request.getStudentId());

        if (existingSubmission.isPresent()) {
            throw new DuplicateResourceException("Assignment already submitted");
        }

        // Check if late
        LocalDateTime now = LocalDateTime.now();
        SubmissionStatus status = now.toLocalDate().isAfter(assignment.getDueDate()) ?
                SubmissionStatus.LATE : SubmissionStatus.SUBMITTED;

        AssignmentSubmission submission = AssignmentSubmission.builder()
                .schoolId(schoolId)
                .assignmentId(request.getAssignmentId())
                .studentId(request.getStudentId())
                .submissionDate(now)
                .submissionText(request.getSubmissionText())
                .attachmentUrl(request.getAttachmentUrl())
                .status(status)
                .build();

        submission = submissionRepository.save(submission);

        log.info("<== Assignment submitted successfully");

        return ApiResponse.success("Assignment submitted successfully",
                mapToSubmissionResponse(submission, assignment));
    }

    @Override
    public ApiResponse<AssignmentSubmissionResponse> gradeSubmission(GradeSubmissionRequest request) {
        log.info("==> Grading submission: {}", request.getSubmissionId());

        AssignmentSubmission submission = submissionRepository.findById(request.getSubmissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment submission", request.getSubmissionId().toString()));

        AssignmentSubmission finalSubmission = submission;
        Assignment assignment = assignmentRepository.findById(submission.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", finalSubmission.getAssignmentId().toString()));

        // Validate marks
        if (request.getMarksObtained().compareTo(assignment.getMaxMarks()) > 0) {
            throw new InvalidRequestException("Marks obtained cannot exceed maximum marks");
        }

        submission.setMarksObtained(request.getMarksObtained());
        submission.setFeedback(request.getFeedback());
        submission.setGradedBy(request.getGradedBy());
        submission.setGradedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.GRADED);

        submission = submissionRepository.save(submission);

        log.info("<== Submission graded successfully");

        return ApiResponse.success("Submission graded successfully",
                mapToSubmissionResponse(submission, assignment));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<AssignmentSubmissionResponse>> getAssignmentSubmissions(Long assignmentId) {
        log.info("==> Fetching submissions for assignment: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId.toString()));

        List<AssignmentSubmission> submissions = submissionRepository
                .findByAssignmentIdOrderBySubmissionDateDesc(assignmentId);

        List<AssignmentSubmissionResponse> responses = submissions.stream()
                .map(submission -> mapToSubmissionResponse(submission, assignment))
                .collect(Collectors.toList());

        log.info("<== Retrieved {} submissions", responses.size());

        return ApiResponse.success("Assignment submissions retrieved successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<AssignmentSubmissionResponse> getStudentSubmission(Long assignmentId, Long studentId) {
        log.info("==> Fetching submission for assignment: {}, student: {}", assignmentId, studentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", assignmentId.toString()));

        AssignmentSubmission submission = submissionRepository
                .findByAssignmentIdAndStudentId(assignmentId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));

        log.info("<== Submission retrieved");

        return ApiResponse.success("Submission retrieved successfully",
                mapToSubmissionResponse(submission, assignment));
    }

    @Override
    public ApiResponse<AssignmentSubmissionResponse> updateSubmission(Long submissionId, UpdateSubmissionRequest request) {
        log.info("==> Updating submission: {}", submissionId);

        AssignmentSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment submission", submissionId.toString()));

        AssignmentSubmission finalSubmission = submission;
        Assignment assignment = assignmentRepository.findById(submission.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", finalSubmission.getAssignmentId().toString()));

        if (request.getSubmissionText() != null) {
            submission.setSubmissionText(request.getSubmissionText());
        }
        if (request.getAttachmentUrl() != null) {
            submission.setAttachmentUrl(request.getAttachmentUrl());
        }

        submission.setSubmissionDate(LocalDateTime.now());
        submission = submissionRepository.save(submission);

        log.info("<== Submission updated");

        return ApiResponse.success("Submission updated successfully",
                mapToSubmissionResponse(submission, assignment));
    }

    // ==================== Helper Methods ====================

    private AssignmentResponse mapToAssignmentResponse(Assignment assignment, SectionSubject sectionSubject) {
        Section section = sectionSubject != null ?
                sectionRepository.findById(sectionSubject.getSectionId()).orElse(null) : null;
        Subject subject = sectionSubject != null ?
                subjectRepository.findById(sectionSubject.getSubjectId()).orElse(null) : null;
        Grade grade = section != null ?
                gradeRepository.findById(section.getGradeId()).orElse(null) : null;

        long totalSubmissions = submissionRepository.countByAssignmentId(assignment.getId());
        long gradedSubmissions = submissionRepository.countByAssignmentIdAndStatus(
                assignment.getId(), SubmissionStatus.GRADED);

        return AssignmentResponse.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .description(assignment.getDescription())
                .subjectName(subject != null ? subject.getSubjectName() : null)
                .sectionName(section != null ? section.getSectionName() : null)
                .gradeName(grade != null ? grade.getGradeName() : null)
                .assignmentDate(assignment.getAssignmentDate())
                .dueDate(assignment.getDueDate())
                .maxMarks(assignment.getMaxMarks())
                .attachmentUrl(assignment.getAttachmentUrl())
                .totalSubmissions((int) totalSubmissions)
                .gradedSubmissions((int) gradedSubmissions)
                .isActive(assignment.getIsActive())
                .build();
    }

    private AssignmentSubmissionResponse mapToSubmissionResponse(AssignmentSubmission submission,
                                                                 Assignment assignment) {
        return AssignmentSubmissionResponse.builder()
                .id(submission.getId())
                .assignmentTitle(assignment.getTitle())
                .studentName(null) // TODO: Fetch from user service
                .studentId(submission.getStudentId())
                .submissionDate(submission.getSubmissionDate())
                .submissionText(submission.getSubmissionText())
                .attachmentUrl(submission.getAttachmentUrl())
                .maxMarks(assignment.getMaxMarks())
                .marksObtained(submission.getMarksObtained())
                .feedback(submission.getFeedback())
                .status(submission.getStatus().name())
                .isLate(submission.getStatus() == SubmissionStatus.LATE)
                .gradedByName(null) // TODO: Fetch from user service
                .gradedAt(submission.getGradedAt())
                .build();
    }
}