package com.sms.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class SMSException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;
    
    public SMSException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        this.errorCode = "SMS_ERROR";
    }
    
    public SMSException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = "SMS_ERROR";
    }
    
    public SMSException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}