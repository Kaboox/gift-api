package org.example.giftapi.common.handling;

import org.example.giftapi.common.exception.GiftException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GiftException.class)
    public ResponseEntity<ExceptionDTO> handleGiftException(GiftException exception) {
        return new ResponseEntity<>(new ExceptionDTO(exception.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDTO> handleMehtodArgumentNotValidException(MethodArgumentNotValidException exception) {
        ValidationErrorDTO errorDto = new ValidationErrorDTO();
        exception.getFieldErrors().forEach(fieldError -> {
            errorDto.addViolation(fieldError.getField(), fieldError.getDefaultMessage());
        });
        return new ResponseEntity<>(errorDto, HttpStatus.BAD_REQUEST);
    }
}
