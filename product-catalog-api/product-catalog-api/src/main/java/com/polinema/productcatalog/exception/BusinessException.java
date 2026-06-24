package com.polinema.productcatalog.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends BaseApiException {
    public BusinessException(String message, String errorCode) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message, errorCode);
    }
}
