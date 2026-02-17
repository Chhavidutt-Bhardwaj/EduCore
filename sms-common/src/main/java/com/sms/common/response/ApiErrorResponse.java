package com.sms.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
        String status, // "error"
        Instant timestamp,
        int code, // HTTP status code
        String error, // HTTP status reason phrase
        String message,
        List<ValidationError> details, // For validation errors
        String stackTrace // ONLY in dev/staging
) {
    public ApiErrorResponse(HttpStatus status, String message, List<ValidationError> details, String stackTrace) {
        this("error", Instant.now(), status.value(), status.getReasonPhrase(), message, details, stackTrace);
    }

    // Convenience factory methods
    public static ApiErrorResponse of(HttpStatus status, String message) {
        return new ApiErrorResponse(status, message, null, null);
    }

    public static ApiErrorResponse of(HttpStatus status, String message, List<ValidationError> details) {
        return new ApiErrorResponse(status, message, details, null);
    }
}
