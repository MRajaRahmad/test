package com.polinema.productcatalog.exception;

import com.polinema.productcatalog.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleBaseApiException(BaseApiException ex) {
        log.warn("API Exception occurred: {} - Status: {}", ex.getMessage(), ex.getStatus());
        Map<String, Object> errors = new HashMap<>();
        errors.put("errorCode", ex.getErrorCode());
        if (ex.getErrors() != null) {
            errors.putAll(ex.getErrors());
        }
        ApiResponse<Void> response = ApiResponse.error(ex.getMessage(), errors);
        return new ResponseEntity<>(response, ex.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        log.warn("Validation exception occurred: {}", ex.getMessage());
        Map<String, Object> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        ApiResponse<Void> response = ApiResponse.error("Validasi gagal", errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleBindException(BindException ex) {
        log.warn("Binding exception occurred: {}", ex.getMessage());
        Map<String, Object> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        ApiResponse<Void> response = ApiResponse.error("Validasi gagal", errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Internal Server Error occurred: ", ex);
        Map<String, Object> errors = new HashMap<>();
        errors.put("errorCode", "INTERNAL_SERVER_ERROR");
        ApiResponse<Void> response = ApiResponse.error("Terjadi kesalahan pada server", errors);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
