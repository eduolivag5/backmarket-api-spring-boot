package com.backmarket.exception;

import com.backmarket.dto.ApiResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /* Invalid filter / pagination values (bad limit, page, sort, malformed lists...) */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDto<?>> handleBadRequest (IllegalArgumentException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponseDto<>(
                true, "Error: " + ex.getMessage(), null
        ));
    }

    /* Query params with the wrong type, e.g. limit=abc or id=not-a-uuid */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseDto<?>> handleTypeMismatch (MethodArgumentTypeMismatchException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponseDto<>(
                true, "Error: invalid value for parameter '" + ex.getName() + "'.", null
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<?>> handleException (Exception ex){
        return ResponseEntity.ok(new ApiResponseDto<>(
                true, "Error: " + ex.getMessage(), null
        ));
    }

}
