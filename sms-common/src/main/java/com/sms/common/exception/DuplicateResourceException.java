package com.sms.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends SMSException {
    public DuplicateResourceException(String resource, String field, String value) {
        super(String.format("%s already exists with %s: %s", resource, field, value), 
              HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }
    
    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }
}