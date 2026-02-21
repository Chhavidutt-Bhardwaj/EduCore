// File: sms-student-service/src/main/java/com/sms/student/client/dto/CreateUserRequest.java
package com.sms.student.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String userType; // STUDENT, PARENT, TEACHER, etc.
    private String profilePictureUrl;
}