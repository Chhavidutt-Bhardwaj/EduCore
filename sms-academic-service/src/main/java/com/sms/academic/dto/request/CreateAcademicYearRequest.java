package com.sms.academic.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

// Academic Year & Term DTOs
@Data
public class CreateAcademicYearRequest {
    @NotBlank(message = "Year name is required")
    private String yearName;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    private Boolean isCurrent = false;
}


