// File: sms-student-service/src/main/java/com/sms/student/client/UserServiceClient.java
package com.sms.student.client;

import com.sms.common.response.ApiResponse;
import com.sms.student.client.dto.CreateUserRequest;
import com.sms.student.client.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;

@FeignClient(name = "sms-user-service", url = "${services.user-service.url}")
public interface UserServiceClient {
    
    @GetMapping("/api/users/{userId}")
    Map<String, Object> getUserById(@PathVariable("userId") Long userId);
    
    @GetMapping("/api/schools/{schoolId}")
    Map<String, Object> getSchoolById(@PathVariable("schoolId") Long schoolId);

    @PostMapping("/api/users")
    ApiResponse<UserResponse> createUser(CreateUserRequest createUserRequest);
}