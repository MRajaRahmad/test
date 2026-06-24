package com.polinema.productcatalog.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public abstract class BaseApiException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;
    private final Map<String, Object> errors;

    protected BaseApiException(HttpStatus status, String message, String errorCode, Map<String, Object> errors) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.errors = errors;
    }

    protected BaseApiException(HttpStatus status, String message, String errorCode) {
        this(status, message, errorCode, null);
    }
}
