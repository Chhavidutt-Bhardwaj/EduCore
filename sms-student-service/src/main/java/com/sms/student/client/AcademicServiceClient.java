// File: sms-student-service/src/main/java/com/sms/student/client/AcademicServiceClient.java
package com.sms.student.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "sms-academic-service", url = "${services.academic-service.url}")
public interface AcademicServiceClient {
    
    @GetMapping("/api/academic/grades/{gradeId}")
    Map<String, Object> getGradeById(@PathVariable("gradeId") Long gradeId);
    
    @GetMapping("/api/academic/sections/{sectionId}")
    Map<String, Object> getSectionById(@PathVariable("sectionId") Long sectionId);
    
    @GetMapping("/api/academic/years/{yearId}")
    Map<String, Object> getAcademicYearById(@PathVariable("yearId") Long yearId);
}