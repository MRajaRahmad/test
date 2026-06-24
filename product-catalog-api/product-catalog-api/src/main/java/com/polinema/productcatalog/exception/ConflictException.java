package com.polinema.productcatalog.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends BaseApiException {
    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message, "DATA_CONFLICT");
    }
}
