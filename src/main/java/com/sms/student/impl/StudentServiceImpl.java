package com.sms.student.impl;

import com.sms.common.exception.DuplicateResourceException;
import com.sms.common.exception.InvalidRequestException;
import com.sms.common.exception.ResourceNotFoundException;
import com.sms.common.response.ApiResponse;
import com.sms.student.client.AcademicServiceClient;
import com.sms.student.client.UserServiceClient;
import com.sms.student.client.dto.CreateUserRequest;
import com.sms.student.client.dto.UserResponse;
import com.sms.student.config.TenantContext;
import com.sms.student.dto.request.*;
import com.sms.student.dto.response.*;
import com.sms.student.entity.*;
import com.sms.student.enums.*;
import com.sms.student.repository.*;
import com.sms.student.service.StudentService;
import com.sms.student.utility.PasswordGenerator;
import com.sms.student.utility.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final GuardianRepository guardianRepository;
    private final StudentDocumentRepository documentRepository;
    private final StudentHealthRecordRepository healthRecordRepository;
    private final UserServiceClient userServiceClient;
    private final AcademicServiceClient academicServiceClient;

    @Override
    public ApiResponse<StudentResponse> admitStudent(AdmitStudentRequest request) {
        log.info("==> Admitting new student: {}", request.getAdmissionNumber());

        Long schoolId = TenantContext.getTenantId();

        // Validate school exists in user service
        try {
            Map<String, Object> school = userServiceClient.getSchoolById(schoolId);
            if (school == null) {
                throw new InvalidRequestException("School not found with ID: " + schoolId);
            }
        } catch (Exception e) {
            log.error("Failed to validate school: {}", e.getMessage());
            throw new InvalidRequestException("Could not validate school: " + e.getMessage());
        }

        // Check if admission number already exists
        if (studentRepository.existsBySchoolIdAndAdmissionNumber(schoolId, request.getAdmissionNumber())) {
            throw new DuplicateResourceException("Student", "admission number", request.getAdmissionNumber());
        }

        // Step 1: Generate username and password
        String username = UsernameGenerator.generateUsername(request.getAdmissionNumber());
        String temporaryPassword = PasswordGenerator.generateTemporaryPassword(request.getDateOfBirth());

        // Step 2: Generate email if not provided
        String studentEmail = request.getEmail();
        if (studentEmail == null || studentEmail.isBlank()) {
            String schoolDomain = "school.edu";
            try {
                Map<String, Object> school = userServiceClient.getSchoolById(schoolId);
                if (school != null && school.containsKey("subdomain")) {
                    schoolDomain = school.get("subdomain") + ".edu";
                }
            } catch (Exception e) {
                log.warn("Could not fetch school domain: {}", e.getMessage());
            }
            studentEmail = UsernameGenerator.generateEmail(username, schoolDomain);
        }

        // Step 3: Create user account via User Service
        Long userId;
        try {
            CreateUserRequest createUserRequest = CreateUserRequest.builder()
                    .username(username)
                    .email(studentEmail)
                    .password(temporaryPassword)
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .phone(request.getPhoneNumber())
                    .dateOfBirth(request.getDateOfBirth())
                    .gender(request.getGender())
                    .userType("STUDENT")
                    .profilePictureUrl(request.getProfilePictureUrl())
                    .build();

            log.info("Calling User Service to create account for: {}", username);
            ApiResponse<UserResponse> userResponse = userServiceClient.createUser(createUserRequest);

            if (userResponse == null || userResponse.getData() == null) {
                throw new InvalidRequestException("Failed to create user account - null response");
            }

            userId = userResponse.getData().getId();
            log.info("User account created successfully with ID: {}", userId);

        } catch (Exception e) {
            log.error("Error creating user account: {}", e.getMessage(), e);
            throw new InvalidRequestException("Failed to create user account: " + e.getMessage());
        }

        // Step 4: Create student record
        Student student = Student.builder()
                .schoolId(schoolId)
                .userId(userId)
                .admissionNumber(request.getAdmissionNumber())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(Gender.valueOf(request.getGender()))
                .bloodGroup(request.getBloodGroup() != null ? BloodGroup.valueOf(request.getBloodGroup()) : null)
                .phoneNumber(request.getPhoneNumber())
                .email(studentEmail)
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .nationality(request.getNationality())
                .religion(request.getReligion())
                .category(request.getCategory())
                .admissionDate(request.getAdmissionDate())
                .profilePictureUrl(request.getProfilePictureUrl())
                .status(StudentStatus.ACTIVE)
                .remarks(request.getRemarks())
                .build();

        student = studentRepository.save(student);

        log.info("<== Student admitted successfully: {} (ID: {})", student.getAdmissionNumber(), student.getId());
        log.info("Login credentials - Username: {}, Temporary Password: {}", username, temporaryPassword);

        StudentResponse response = mapToStudentResponse(student, null);
        response.setPassword(temporaryPassword);
        response.setUsername(username);

        return ApiResponse.success("Student admitted successfully. Login credentials generated.", response);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentResponse> getStudentById(Long studentId) {
        log.info("==> Fetching student by ID: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        StudentEnrollment currentEnrollment = enrollmentRepository
                .findByStudentIdAndIsCurrentTrue(studentId)
                .orElse(null);

        log.info("<== Student retrieved: {}", student.getAdmissionNumber());

        return ApiResponse.success("Student retrieved successfully",
                mapToStudentResponse(student, currentEnrollment));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentResponse> getStudentByAdmissionNumber(String admissionNumber) {
        log.info("==> Fetching student by admission number: {}", admissionNumber);

        Long schoolId = TenantContext.getTenantId();

        Student student = studentRepository.findBySchoolIdAndAdmissionNumber(schoolId, admissionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with admission number: " + admissionNumber));

        StudentEnrollment currentEnrollment = enrollmentRepository
                .findByStudentIdAndIsCurrentTrue(student.getId())
                .orElse(null);

        log.info("<== Student retrieved: {}", student.getAdmissionNumber());

        return ApiResponse.success("Student retrieved successfully",
                mapToStudentResponse(student, currentEnrollment));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentResponse>> getAllStudents(String status, Pageable pageable) {
        log.info("==> Fetching all students with status: {}", status);

        Long schoolId = TenantContext.getTenantId();

        Page<Student> studentsPage;
        if (status != null && !status.isBlank()) {
            studentsPage = studentRepository.findBySchoolIdAndStatus(
                    schoolId, StudentStatus.valueOf(status), pageable);
        } else {
            studentsPage = studentRepository.findBySchoolId(schoolId, pageable);
        }

        List<StudentResponse> responses = studentsPage.stream()
                .map(student -> {
                    StudentEnrollment enrollment = enrollmentRepository
                            .findByStudentIdAndIsCurrentTrue(student.getId())
                            .orElse(null);
                    return mapToStudentResponse(student, enrollment);
                })
                .collect(Collectors.toList());

        log.info("<== Retrieved {} students", responses.size());

        return ApiResponse.success("Students retrieved successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentResponse>> searchStudents(String search, Pageable pageable) {
        log.info("==> Searching students: {}", search);

        Long schoolId = TenantContext.getTenantId();

        Page<Student> studentsPage = studentRepository.searchStudents(schoolId, search, pageable);

        List<StudentResponse> responses = studentsPage.stream()
                .map(student -> {
                    StudentEnrollment enrollment = enrollmentRepository
                            .findByStudentIdAndIsCurrentTrue(student.getId())
                            .orElse(null);
                    return mapToStudentResponse(student, enrollment);
                })
                .collect(Collectors.toList());

        log.info("<== Found {} students", responses.size());

        return ApiResponse.success("Students found successfully", responses);
    }

    @Override
    public ApiResponse<StudentResponse> updateStudent(Long studentId, UpdateStudentRequest request) {
        log.info("==> Updating student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        if (request.getFirstName() != null) student.setFirstName(request.getFirstName());
        if (request.getLastName() != null) student.setLastName(request.getLastName());
        if (request.getDateOfBirth() != null) student.setDateOfBirth(request.getDateOfBirth());
        if (request.getBloodGroup() != null) student.setBloodGroup(BloodGroup.valueOf(request.getBloodGroup()));
        if (request.getPhoneNumber() != null) student.setPhoneNumber(request.getPhoneNumber());
        if (request.getEmail() != null) student.setEmail(request.getEmail());
        if (request.getAddress() != null) student.setAddress(request.getAddress());
        if (request.getCity() != null) student.setCity(request.getCity());
        if (request.getState() != null) student.setState(request.getState());
        if (request.getPostalCode() != null) student.setPostalCode(request.getPostalCode());
        if (request.getNationality() != null) student.setNationality(request.getNationality());
        if (request.getReligion() != null) student.setReligion(request.getReligion());
        if (request.getCategory() != null) student.setCategory(request.getCategory());
        if (request.getProfilePictureUrl() != null) student.setProfilePictureUrl(request.getProfilePictureUrl());
        if (request.getRemarks() != null) student.setRemarks(request.getRemarks());

        student = studentRepository.save(student);

        StudentEnrollment currentEnrollment = enrollmentRepository
                .findByStudentIdAndIsCurrentTrue(studentId)
                .orElse(null);

        log.info("<== Student updated successfully");

        return ApiResponse.success("Student updated successfully",
                mapToStudentResponse(student, currentEnrollment));
    }

    @Override
    public ApiResponse<Void> updateStudentStatus(Long studentId, String status) {
        log.info("==> Updating student status: {} to {}", studentId, status);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        student.setStatus(StudentStatus.valueOf(status));
        studentRepository.save(student);

        log.info("<== Student status updated successfully");

        return ApiResponse.success("Student status updated successfully");
    }

    @Override
    public ApiResponse<StudentEnrollmentResponse> enrollStudent(EnrollStudentRequest request) {
        log.info("==> Enrolling student: {}", request.getStudentId());

        Long schoolId = TenantContext.getTenantId();

        // Validate student
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        // Validate academic year, grade, and section exist in Academic Service
        try {
            log.info("Validating academic year, grade, and section in Academic Service");
            
            Map<String, Object> academicYear = academicServiceClient.getAcademicYearById(request.getAcademicYearId());
            if (academicYear == null) {
                throw new InvalidRequestException("Academic year not found: " + request.getAcademicYearId());
            }
            
            Map<String, Object> grade = academicServiceClient.getGradeById(request.getGradeId());
            if (grade == null) {
                throw new InvalidRequestException("Grade not found: " + request.getGradeId());
            }
            
            Map<String, Object> section = academicServiceClient.getSectionById(request.getSectionId());
            if (section == null) {
                throw new InvalidRequestException("Section not found: " + request.getSectionId());
            }
            
            log.info("Validation successful - Year: {}, Grade: {}, Section: {}", 
                    academicYear.get("yearName"), grade.get("gradeName"), section.get("sectionName"));
                    
        } catch (Exception e) {
            log.error("Validation failed: {}", e.getMessage());
            throw new InvalidRequestException("Failed to validate enrollment data: " + e.getMessage());
        }

        // Check if already enrolled
        if (enrollmentRepository.existsByStudentIdAndAcademicYearId(
                request.getStudentId(), request.getAcademicYearId())) {
            throw new DuplicateResourceException("Student already enrolled for this academic year");
        }

        // Unmark previous current enrollments
        enrollmentRepository.unmarkCurrentEnrollment(request.getStudentId());

        // Update student roll number
        if (request.getRollNumber() != null) {
            student.setRollNumber(request.getRollNumber());
            studentRepository.save(student);
        }

        // Create enrollment
        StudentEnrollment enrollment = StudentEnrollment.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .academicYearId(request.getAcademicYearId())
                .gradeId(request.getGradeId())
                .sectionId(request.getSectionId())
                .rollNumber(request.getRollNumber())
                .enrollmentDate(request.getEnrollmentDate())
                .isCurrent(true)
                .remarks(request.getRemarks())
                .build();

        enrollment = enrollmentRepository.save(enrollment);

        log.info("<== Student enrolled successfully");

        return ApiResponse.success("Student enrolled successfully",
                mapToEnrollmentResponse(enrollment, student));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentEnrollmentResponse> getCurrentEnrollment(Long studentId) {
        log.info("==> Fetching current enrollment for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        StudentEnrollment enrollment = enrollmentRepository.findByStudentIdAndIsCurrentTrue(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No current enrollment found for student"));

        log.info("<== Current enrollment retrieved");

        return ApiResponse.success("Current enrollment retrieved successfully",
                mapToEnrollmentResponse(enrollment, student));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentEnrollmentResponse>> getStudentEnrollmentHistory(Long studentId) {
        log.info("==> Fetching enrollment history for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        List<StudentEnrollment> enrollments = enrollmentRepository
                .findByStudentIdOrderByAcademicYearIdDesc(studentId);

        List<StudentEnrollmentResponse> responses = enrollments.stream()
                .map(enrollment -> mapToEnrollmentResponse(enrollment, student))
                .collect(Collectors.toList());

        log.info("<== Retrieved {} enrollment records", responses.size());

        return ApiResponse.success("Enrollment history retrieved successfully", responses);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentResponse>> getSectionStudents(Long sectionId) {
        log.info("==> Fetching students for section: {}", sectionId);

        // Validate section exists in Academic Service
        try {
            Map<String, Object> section = academicServiceClient.getSectionById(sectionId);
            if (section == null) {
                throw new ResourceNotFoundException("Section not found: " + sectionId);
            }
            log.info("Section validated: {}", section.get("sectionName"));
        } catch (Exception e) {
            log.error("Section validation failed: {}", e.getMessage());
            throw new InvalidRequestException("Could not validate section: " + e.getMessage());
        }

        List<StudentEnrollment> enrollments = enrollmentRepository
                .findBySectionIdAndIsCurrentTrue(sectionId);

        List<StudentResponse> responses = enrollments.stream()
                .map(enrollment -> {
                    Student student = studentRepository.findById(enrollment.getStudentId())
                            .orElse(null);
                    return student != null ? mapToStudentResponse(student, enrollment) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("<== Retrieved {} students for section", responses.size());

        return ApiResponse.success("Section students retrieved successfully", responses);
    }

    @Override
    public ApiResponse<StudentEnrollmentResponse> promoteStudent(PromoteStudentRequest request) {
        log.info("==> Promoting student: {}", request.getStudentId());

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        // Validate new academic year, grade, and section
        try {
            Map<String, Object> academicYear = academicServiceClient.getAcademicYearById(request.getNewAcademicYearId());
            Map<String, Object> grade = academicServiceClient.getGradeById(request.getNewGradeId());
            Map<String, Object> section = academicServiceClient.getSectionById(request.getNewSectionId());
            
            if (academicYear == null || grade == null || section == null) {
                throw new InvalidRequestException("Invalid promotion data - year, grade or section not found");
            }
            
            log.info("Promoting to: Year: {}, Grade: {}, Section: {}", 
                    academicYear.get("yearName"), grade.get("gradeName"), section.get("sectionName"));
        } catch (Exception e) {
            throw new InvalidRequestException("Failed to validate promotion data: " + e.getMessage());
        }

        // Unmark current enrollment
        enrollmentRepository.unmarkCurrentEnrollment(request.getStudentId());

        // Create new enrollment
        StudentEnrollment newEnrollment = StudentEnrollment.builder()
                .schoolId(TenantContext.getTenantId())
                .studentId(request.getStudentId())
                .academicYearId(request.getNewAcademicYearId())
                .gradeId(request.getNewGradeId())
                .sectionId(request.getNewSectionId())
                .rollNumber(request.getRollNumber())
                .enrollmentDate(LocalDate.now())
                .isCurrent(true)
                .remarks(request.getRemarks())
                .build();

        newEnrollment = enrollmentRepository.save(newEnrollment);

        // Update student roll number
        if (request.getRollNumber() != null) {
            student.setRollNumber(request.getRollNumber());
            studentRepository.save(student);
        }

        log.info("<== Student promoted successfully");

        return ApiResponse.success("Student promoted successfully",
                mapToEnrollmentResponse(newEnrollment, student));
    }

    @Override
    public ApiResponse<Void> transferStudent(TransferStudentRequest request) {
        log.info("==> Transferring student: {}", request.getStudentId());

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        // Update status
        student.setStatus(StudentStatus.TRANSFERRED);
        student.setRemarks("Transferred to: " + request.getTransferSchoolName() +
                " on " + request.getTransferDate() +
                ". Reason: " + request.getReason());
        studentRepository.save(student);

        // Unmark current enrollment
        enrollmentRepository.unmarkCurrentEnrollment(request.getStudentId());

        log.info("<== Student transferred successfully");

        return ApiResponse.success("Student transferred successfully");
    }

    @Override
    public ApiResponse<GuardianResponse> addGuardian(AddGuardianRequest request) {
        log.info("==> Adding guardian for student: {}", request.getStudentId());

        Long schoolId = TenantContext.getTenantId();

        // Validate student exists
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        // ✅ FIX: Use correct repository - guardianRepository instead of studentGuardianRepository
        // Unmark other primaries if this is primary
        if (request.getIsPrimary()) {
            List<Guardian> existingGuardians = guardianRepository
                    .findByStudentIdOrderByIsPrimaryDesc(request.getStudentId());
            existingGuardians.forEach(g -> {
                g.setIsPrimary(false);
                guardianRepository.save(g);
            });
        }

        // Create user account for guardian if email provided
        Long guardianUserId = null;
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            try {
                String guardianUsername = request.getEmail().split("@")[0];
                String temporaryPassword = PasswordGenerator.generateRandomPassword(10);

                CreateUserRequest createUserRequest = CreateUserRequest.builder()
                        .username(guardianUsername)
                        .email(request.getEmail())
                        .password(temporaryPassword)
                        .firstName(request.getFirstName())
                        .lastName(request.getLastName())
                        .phone(request.getPhoneNumber())
                        .userType("PARENT")
                        .profilePictureUrl(request.getProfilePictureUrl())
                        .build();

                log.info("Creating guardian user account in User Service");
                ApiResponse<UserResponse> userResponse = userServiceClient.createUser(createUserRequest);

                if (userResponse != null && userResponse.getData() != null) {
                    guardianUserId = userResponse.getData().getId();
                    log.info("Guardian user account created with ID: {}", guardianUserId);
                    log.info("Guardian credentials - Username: {}, Password: {}", guardianUsername, temporaryPassword);

                    // TODO: Send email with credentials
                    
                }
            } catch (Exception e) {
                log.warn("Could not create user account for guardian: {}", e.getMessage());
                // Continue without user account - guardian can be added later
            }
        }

        Guardian guardian = Guardian.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .userId(guardianUserId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .relation(GuardianRelation.valueOf(request.getRelation()))
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .occupation(request.getOccupation())
                .address(request.getAddress())
                .isPrimary(request.getIsPrimary())
                .isEmergencyContact(request.getIsEmergencyContact())
                .profilePictureUrl(request.getProfilePictureUrl())
                .build();

        guardian = guardianRepository.save(guardian);

        log.info("<== Guardian added successfully: {} (ID: {})", guardian.getFullName(), guardian.getId());

        return ApiResponse.success("Guardian added successfully", mapToGuardianResponse(guardian));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<GuardianResponse>> getStudentGuardians(Long studentId) {
        log.info("==> Fetching guardians for student: {}", studentId);

        // Validate student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        List<Guardian> guardians = guardianRepository.findByStudentIdOrderByIsPrimaryDesc(studentId);

        List<GuardianResponse> responses = guardians.stream()
                .map(this::mapToGuardianResponse)
                .collect(Collectors.toList());

        log.info("<== Retrieved {} guardians", responses.size());

        return ApiResponse.success("Guardians retrieved successfully", responses);
    }

    @Override
    public ApiResponse<GuardianResponse> updateGuardian(Long guardianId, UpdateGuardianRequest request) {
        log.info("==> Updating guardian: {}", guardianId);

        Guardian guardian = guardianRepository.findById(guardianId)
                .orElseThrow(() -> new ResourceNotFoundException("Guardian", guardianId.toString()));

        if (request.getFirstName() != null) guardian.setFirstName(request.getFirstName());
        if (request.getLastName() != null) guardian.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) guardian.setPhoneNumber(request.getPhoneNumber());
        if (request.getEmail() != null) guardian.setEmail(request.getEmail());
        if (request.getOccupation() != null) guardian.setOccupation(request.getOccupation());
        if (request.getAddress() != null) guardian.setAddress(request.getAddress());
        if (request.getIsEmergencyContact() != null) guardian.setIsEmergencyContact(request.getIsEmergencyContact());
        if (request.getProfilePictureUrl() != null) guardian.setProfilePictureUrl(request.getProfilePictureUrl());

        guardian = guardianRepository.save(guardian);

        log.info("<== Guardian updated successfully");

        return ApiResponse.success("Guardian updated successfully", mapToGuardianResponse(guardian));
    }

    @Override
    public ApiResponse<Void> deleteGuardian(Long guardianId) {
        log.info("==> Deleting guardian: {}", guardianId);

        Guardian guardian = guardianRepository.findById(guardianId)
                .orElseThrow(() -> new ResourceNotFoundException("Guardian", guardianId.toString()));

        if (guardian.getIsPrimary()) {
            throw new InvalidRequestException("Cannot delete primary guardian. Please set another guardian as primary first.");
        }

        guardianRepository.delete(guardian);

        log.info("<== Guardian deleted successfully");

        return ApiResponse.success("Guardian deleted successfully");
    }

    @Override
    public ApiResponse<Void> setPrimaryGuardian(Long guardianId) {
        log.info("==> Setting primary guardian: {}", guardianId);

        Guardian guardian = guardianRepository.findById(guardianId)
                .orElseThrow(() -> new ResourceNotFoundException("Guardian", guardianId.toString()));

        // Unmark other guardians for this student
        List<Guardian> studentGuardians = guardianRepository
                .findByStudentIdOrderByIsPrimaryDesc(guardian.getStudentId());

        studentGuardians.forEach(g -> {
            g.setIsPrimary(false);
            guardianRepository.save(g);
        });

        // Set this guardian as primary
        guardian.setIsPrimary(true);
        guardianRepository.save(guardian);

        log.info("<== Primary guardian set successfully");

        return ApiResponse.success("Primary guardian set successfully");
    }

    @Override
    public ApiResponse<StudentDocumentResponse> uploadDocument(UploadDocumentRequest request) {
        log.info("==> Uploading document for student: {}", request.getStudentId());

        Long schoolId = TenantContext.getTenantId();

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        StudentDocument document = StudentDocument.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .documentType(DocumentType.valueOf(request.getDocumentType()))
                .documentName(request.getDocumentName())
                .documentUrl(request.getDocumentUrl())
                .fileSize(request.getFileSize())
                .fileType(request.getFileType())
                .description(request.getDescription())
                .uploadedBy(request.getUploadedBy())
                .build();

        document = documentRepository.save(document);

        log.info("<== Document uploaded successfully: {}", document.getDocumentName());

        return ApiResponse.success("Document uploaded successfully", mapToDocumentResponse(document));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<StudentDocumentResponse>> getStudentDocuments(Long studentId) {
        log.info("==> Fetching documents for student: {}", studentId);

        // Validate student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        List<StudentDocument> documents = documentRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        List<StudentDocumentResponse> responses = documents.stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());

        log.info("<== Retrieved {} documents", responses.size());

        return ApiResponse.success("Documents retrieved successfully", responses);
    }

    @Override
    public ApiResponse<Void> deleteDocument(Long documentId) {
        log.info("==> Deleting document: {}", documentId);

        StudentDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId.toString()));

        documentRepository.delete(document);

        log.info("<== Document deleted successfully");

        return ApiResponse.success("Document deleted successfully");
    }

    @Override
    public ApiResponse<StudentHealthRecordResponse> createOrUpdateHealthRecord(HealthRecordRequest request) {
        log.info("==> Creating/Updating health record for student: {}", request.getStudentId());

        Long schoolId = TenantContext.getTenantId();

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.getStudentId().toString()));

        StudentHealthRecord healthRecord = healthRecordRepository.findByStudentId(request.getStudentId())
                .orElse(StudentHealthRecord.builder()
                        .schoolId(schoolId)
                        .studentId(request.getStudentId())
                        .build());

        healthRecord.setHeight(request.getHeight());
        healthRecord.setWeight(request.getWeight());
        healthRecord.setAllergies(request.getAllergies());
        healthRecord.setMedicalConditions(request.getMedicalConditions());
        healthRecord.setMedications(request.getMedications());
        healthRecord.setImmunizationRecords(request.getImmunizationRecords());
        healthRecord.setEmergencyInstructions(request.getEmergencyInstructions());
        healthRecord.setDoctorName(request.getDoctorName());
        healthRecord.setDoctorPhone(request.getDoctorPhone());
        healthRecord.setLastCheckupDate(request.getLastCheckupDate());

        healthRecord = healthRecordRepository.save(healthRecord);

        log.info("<== Health record saved successfully");

        return ApiResponse.success("Health record saved successfully",
                mapToHealthRecordResponse(healthRecord, student));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentHealthRecordResponse> getHealthRecord(Long studentId) {
        log.info("==> Fetching health record for student: {}", studentId);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId.toString()));

        StudentHealthRecord healthRecord = healthRecordRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Health record not found for student"));

        log.info("<== Health record retrieved");

        return ApiResponse.success("Health record retrieved successfully",
                mapToHealthRecordResponse(healthRecord, student));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<StudentStatisticsResponse> getStudentStatistics() {
        log.info("==> Generating student statistics");

        Long schoolId = TenantContext.getTenantId();

        long totalStudents = studentRepository.countBySchoolId(schoolId);
        long activeStudents = studentRepository.countBySchoolIdAndStatus(schoolId, StudentStatus.ACTIVE);
        long inactiveStudents = studentRepository.countBySchoolIdAndStatus(schoolId, StudentStatus.INACTIVE);
        long transferredStudents = studentRepository.countBySchoolIdAndStatus(schoolId, StudentStatus.TRANSFERRED);
        long graduatedStudents = studentRepository.countBySchoolIdAndStatus(schoolId, StudentStatus.GRADUATED);
        
        // Calculate gender-wise statistics
        long maleStudents = studentRepository.countBySchoolIdAndGender(schoolId, Gender.MALE);
        long femaleStudents = studentRepository.countBySchoolIdAndGender(schoolId, Gender.FEMALE);
        
        // Calculate new admissions this year
        LocalDate yearStart = LocalDate.now().withDayOfYear(1);
        long newAdmissionsThisYear = studentRepository.countBySchoolIdAndAdmissionDateAfter(schoolId, yearStart);

        StudentStatisticsResponse response = StudentStatisticsResponse.builder()
                .totalStudents(totalStudents)
                .activeStudents(activeStudents)
                .inactiveStudents(inactiveStudents)
                .transferredStudents(transferredStudents)
                .graduatedStudents(graduatedStudents)
                .maleStudents(maleStudents)
                .femaleStudents(femaleStudents)
                .newAdmissionsThisYear(newAdmissionsThisYear)
                .gradeWiseCount(new HashMap<>()) // TODO: Implement grade-wise count
                .categoryWiseCount(new HashMap<>()) // TODO: Implement category-wise count
                .build();

        log.info("<== Statistics generated - Total: {}, Active: {}, Male: {}, Female: {}", 
                totalStudents, activeStudents, maleStudents, femaleStudents);

        return ApiResponse.success("Statistics generated successfully", response);
    }

    // ==================== Helper Mapper Methods ====================

    private StudentResponse mapToStudentResponse(Student student, StudentEnrollment enrollment) {
        int age = Period.between(student.getDateOfBirth(), LocalDate.now()).getYears();

        // Fetch school name from User Service
        String schoolName = null;
        try {
            Map<String, Object> school = userServiceClient.getSchoolById(student.getSchoolId());
            if (school != null) {
                schoolName = (String) school.get("schoolName");
            }
        } catch (Exception e) {
            log.debug("Could not fetch school name: {}", e.getMessage());
        }

        // Fetch enrollment details from Academic Service
        String gradeName = null;
        String sectionName = null;
        String academicYearName = null;

        if (enrollment != null) {
            try {
                Map<String, Object> grade = academicServiceClient.getGradeById(enrollment.getGradeId());
                if (grade != null) gradeName = (String) grade.get("gradeName");

                Map<String, Object> section = academicServiceClient.getSectionById(enrollment.getSectionId());
                if (section != null) sectionName = (String) section.get("sectionName");

                Map<String, Object> academicYear = academicServiceClient.getAcademicYearById(enrollment.getAcademicYearId());
                if (academicYear != null) academicYearName = (String) academicYear.get("yearName");
            } catch (Exception e) {
                log.debug("Could not fetch enrollment details: {}", e.getMessage());
            }
        }

        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUserId())
                .admissionNumber(student.getAdmissionNumber())
                .rollNumber(student.getRollNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .age(age)
                .gender(student.getGender().name())
                .bloodGroup(student.getBloodGroup() != null ? student.getBloodGroup().name() : null)
                .phoneNumber(student.getPhoneNumber())
                .email(student.getEmail())
                .address(student.getAddress())
                .city(student.getCity())
                .state(student.getState())
                .postalCode(student.getPostalCode())
                .nationality(student.getNationality())
                .religion(student.getReligion())
                .category(student.getCategory())
                .admissionDate(student.getAdmissionDate())
                .profilePictureUrl(student.getProfilePictureUrl())
                .status(student.getStatus().name())
                .remarks(student.getRemarks())
                .currentGrade(gradeName)
                .currentSection(sectionName)
                .currentAcademicYear(academicYearName)
                .schoolName(schoolName)
                .createdAt(student.getCreatedAt())
                .build();
    }

    private StudentEnrollmentResponse mapToEnrollmentResponse(StudentEnrollment enrollment, Student student) {
        // Fetch enrollment details from Academic Service
        String academicYearName = null;
        String gradeName = null;
        String sectionName = null;

        try {
            Map<String, Object> academicYear = academicServiceClient.getAcademicYearById(enrollment.getAcademicYearId());
            if (academicYear != null) academicYearName = (String) academicYear.get("yearName");

            Map<String, Object> grade = academicServiceClient.getGradeById(enrollment.getGradeId());
            if (grade != null) gradeName = (String) grade.get("gradeName");

            Map<String, Object> section = academicServiceClient.getSectionById(enrollment.getSectionId());
            if (section != null) sectionName = (String) section.get("sectionName");
        } catch (Exception e) {
            log.debug("Could not fetch enrollment details: {}", e.getMessage());
        }

        return StudentEnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(student.getId())
                .studentName(student.getFullName())
                .admissionNumber(student.getAdmissionNumber())
                .academicYearId(enrollment.getAcademicYearId())
                .academicYearName(academicYearName)
                .gradeId(enrollment.getGradeId())
                .gradeName(gradeName)
                .sectionId(enrollment.getSectionId())
                .sectionName(sectionName)
                .rollNumber(enrollment.getRollNumber())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .isCurrent(enrollment.getIsCurrent())
                .remarks(enrollment.getRemarks())
                .build();
    }

    private GuardianResponse mapToGuardianResponse(Guardian guardian) {
        return GuardianResponse.builder()
                .id(guardian.getId())
                .studentId(guardian.getStudentId())
                .userId(guardian.getUserId())
                .firstName(guardian.getFirstName())
                .lastName(guardian.getLastName())
                .fullName(guardian.getFullName())
                .relation(guardian.getRelation().name())
                .phoneNumber(guardian.getPhoneNumber())
                .email(guardian.getEmail())
                .occupation(guardian.getOccupation())
                .address(guardian.getAddress())
                .isPrimary(guardian.getIsPrimary())
                .isEmergencyContact(guardian.getIsEmergencyContact())
                .profilePictureUrl(guardian.getProfilePictureUrl())
                .hasUserAccount(guardian.getUserId() != null)
                .build();
    }

    private StudentDocumentResponse mapToDocumentResponse(StudentDocument document) {
        // Fetch uploader name from User Service
        String uploadedByName = null;
        if (document.getUploadedBy() != null) {
            try {
                Map<String, Object> user = userServiceClient.getUserById(document.getUploadedBy());
                if (user != null) {
                    uploadedByName = user.get("firstName") + " " + user.get("lastName");
                }
            } catch (Exception e) {
                log.debug("Could not fetch uploader name: {}", e.getMessage());
            }
        }

        return StudentDocumentResponse.builder()
                .id(document.getId())
                .studentId(document.getStudentId())
                .documentType(document.getDocumentType().name())
                .documentName(document.getDocumentName())
                .documentUrl(document.getDocumentUrl())
                .fileSize(document.getFileSize())
                .fileType(document.getFileType())
                .description(document.getDescription())
                .uploadedByName(uploadedByName)
                .uploadedAt(document.getCreatedAt())
                .build();
    }

    private StudentHealthRecordResponse mapToHealthRecordResponse(StudentHealthRecord healthRecord, Student student) {
        return StudentHealthRecordResponse.builder()
                .id(healthRecord.getId())
                .studentId(healthRecord.getStudentId())
                .studentName(student.getFullName())
                .height(healthRecord.getHeight())
                .weight(healthRecord.getWeight())
                .allergies(healthRecord.getAllergies())
                .medicalConditions(healthRecord.getMedicalConditions())
                .medications(healthRecord.getMedications())
                .immunizationRecords(healthRecord.getImmunizationRecords())
                .emergencyInstructions(healthRecord.getEmergencyInstructions())
                .doctorName(healthRecord.getDoctorName())
                .doctorPhone(healthRecord.getDoctorPhone())
                .lastCheckupDate(healthRecord.getLastCheckupDate())
                .lastUpdated(healthRecord.getUpdatedAt())
                .build();
    }
}