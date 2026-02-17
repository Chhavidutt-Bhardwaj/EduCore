package com.sms.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends SMSException {
    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}