// File: sms-student-service/src/main/java/com/sms/student/dto/request/UpdateStudentRequest.java
package com.sms.student.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStudentRequest {
    
    @Size(max = 100)
    private String firstName;
    
    @Size(max = 100)
    private String lastName;
    
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @Pattern(regexp = "A_POSITIVE|A_NEGATIVE|B_POSITIVE|B_NEGATIVE|O_POSITIVE|O_NEGATIVE|AB_POSITIVE|AB_NEGATIVE", 
             message = "Invalid blood group")
    private String bloodGroup;
    
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String phoneNumber;
    
    @Email(message = "Invalid email address")
    private String email;
    
    @Size(max = 500)
    private String address;
    
    @Size(max = 100)
    private String city;
    
    @Size(max = 100)
    private String state;
    
    @Size(max = 20)
    private String postalCode;
    
    @Size(max = 100)
    private String nationality;
    
    @Size(max = 100)
    private String religion;
    
    @Size(max = 100)
    private String category;
    
    private String profilePictureUrl;
    
    private String remarks;
}