// File: sms-student-service/src/main/java/com/sms/student/dto/request/UpdateGuardianRequest.java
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
public class UpdateGuardianRequest {
    
    @Size(max = 100)
    private String firstName;
    
    @Size(max = 100)
    private String lastName;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String phoneNumber;
    
    @Email(message = "Invalid email address")
    private String email;
    
    @Size(max = 200)
    private String occupation;
    
    @Size(max = 500)
    private String address;
    
    private Boolean isEmergencyContact;
    
    private String profilePictureUrl;
}