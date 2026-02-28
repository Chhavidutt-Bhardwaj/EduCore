package com.sms.academic.client;

import com.sms.academic.client.dto.StudentDto;
import com.sms.academic.client.dto.StudentEnrollmentDto;
import com.sms.academic.client.dto.StudentEnrollmentHistoryDto;
import com.sms.common.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "sms-student-service", url = "${services.student-service.url:http://localhost:8090}")
public interface StudentServiceClient {

    @GetMapping("/api/students/{studentId}")
    ApiResponse<StudentDto> getStudentById(@PathVariable("studentId") Long studentId);

    @GetMapping("/api/students/section/{sectionId}/year/{academicYearId}")
    ApiResponse<List<StudentDto>> getStudentsBySection(
            @PathVariable("sectionId") Long sectionId,
            @PathVariable("academicYearId") Long academicYearId);

    @GetMapping("/api/students/{studentId}/enrollment/current")
    ApiResponse<StudentEnrollmentDto> getCurrentEnrollment(@PathVariable("studentId") Long studentId);

    @GetMapping("/api/students/{studentId}/enrollments")
    ApiResponse<StudentEnrollmentHistoryDto> getEnrollmentHistory(@PathVariable("studentId") Long studentId);

    @PostMapping("/api/students/{studentId}/enrollments")
    ApiResponse<StudentEnrollmentDto> enrollStudent(
            @PathVariable("studentId") Long studentId,
            @RequestBody StudentEnrollmentDto request);

    @PutMapping("/api/students/{studentId}/promote")
    ApiResponse<StudentEnrollmentDto> promoteStudent(
            @PathVariable("studentId") Long studentId,
            @RequestBody StudentEnrollmentDto request);
}