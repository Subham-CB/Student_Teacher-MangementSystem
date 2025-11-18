package com.example.demo.exception;


import com.example.demo.dto.ExceptionDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionDto> handleNotFound(ResourceNotFoundException ex){

        return new ResponseEntity<>(new ExceptionDto(
                HttpStatus.NOT_FOUND.value(),ex.getMessage()),HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ExceptionDto> handleBadRequest(IllegalArgumentException ex){

       return new ResponseEntity<>(new ExceptionDto(
               HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.getMessage()),HttpStatus.INTERNAL_SERVER_ERROR);

    }

}
