package com.example.ware.exception;

import com.example.ware.dto.ExceptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConflictException.class)
    public ExceptionResponse handleConflictException(ConflictException ex) {
        return new ExceptionResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ExceptionResponse handleNotFoundException(NotFoundException ex) {
        return new ExceptionResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
