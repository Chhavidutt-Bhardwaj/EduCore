package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class MonthlyAttendance {
    private String month;
    private Integer totalDays;
    private Integer presentDays;
    private Double percentage;
}
