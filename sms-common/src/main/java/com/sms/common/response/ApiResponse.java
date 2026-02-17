package com.sms.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private String status; // "success" or "error"
    private String message;
    private T data;
    private Meta meta;

    // Error-specific fields
    private Instant timestamp;
    private Integer code;
    private String errorReason;
    private List<ValidationError> details;
    private String path;

    // Success factory methods
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status("success")
                .message(message)
                .data(data)
                .code(200)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data, Meta meta) {
        return ApiResponse.<T>builder()
                .status("success")
                .message(message)
                .data(data)
                .meta(meta)
                .code(200)
                .timestamp(Instant.now())
                .build();
    }

    public static ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
                .status("success")
                .message(message)
                .code(200)
                .timestamp(Instant.now())
                .build();
    }

    // Error factory methods
    public static ApiResponse<Void> error(HttpStatus status, String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .message(message)
                .timestamp(Instant.now())
                .code(status.value())
                .errorReason(status.getReasonPhrase())
                .build();
    }

    public static ApiResponse<Void> error(HttpStatus status, String message, String path) {
        return ApiResponse.<Void>builder()
                .status("error")
                .message(message)
                .timestamp(Instant.now())
                .code(status.value())
                .errorReason(status.getReasonPhrase())
                .path(path)
                .build();
    }

    public static ApiResponse<Void> error(HttpStatus status, String message,
                                          List<ValidationError> details, String path) {
        return ApiResponse.<Void>builder()
                .status("error")
                .message(message)
                .timestamp(Instant.now())
                .code(status.value())
                .errorReason(status.getReasonPhrase())
                .details(details)
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message, T data) {
        return ApiResponse.<T>builder()
                .status("error")
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .code(status.value())
                .errorReason(status.getReasonPhrase())
                .build();
    }
}