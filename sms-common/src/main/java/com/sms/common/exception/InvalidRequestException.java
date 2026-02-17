package com.sms.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidRequestException extends SMSException {
    public InvalidRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
    }
}