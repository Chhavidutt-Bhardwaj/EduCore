package com.sms.academic.client;

import com.sms.academic.client.dto.AttendanceSummaryDto;
import com.sms.common.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "sms-attendance-service", url = "${services.attendance-service.url:http://localhost:8085}")
public interface AttendanceServiceClient {

    @GetMapping("/api/attendance/student/{studentId}/summary")
    ApiResponse<AttendanceSummaryDto> getStudentAttendanceSummary(
            @PathVariable("studentId") Long studentId,
            @RequestParam("academicYearId") Long academicYearId);
}