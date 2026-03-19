// File: sms-student-service/src/main/java/com/sms/student/dto/request/AddGuardianRequest.java
package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddGuardianRequest {
    
    @NotNull(message = "Student ID is required")
    private Long studentId;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;
    
    @NotBlank(message = "Relation is required")
    @Pattern(regexp = "FATHER|MOTHER|GRANDFATHER|GRANDMOTHER|UNCLE|AUNT|BROTHER|SISTER|GUARDIAN|OTHER", 
             message = "Invalid relation")
    private String relation;
    
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String phoneNumber;
    
    @Email(message = "Invalid email address")
    private String email;
    
    @Size(max = 200)
    private String occupation;
    
    @Size(max = 500)
    private String address;
    
    private Boolean isPrimary = false;
    
    private Boolean isEmergencyContact = false;
    
    private String profilePictureUrl;
}