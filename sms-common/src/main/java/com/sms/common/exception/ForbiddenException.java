package com.sms.common.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends SMSException {
    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
}