package org.example.backend.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.example.backend.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionController {
    @ExceptionHandler(SaleItemNotFoundException.class)
    public ResponseEntity<MyErrorResponse> handleSaleItemNotFoundException(
            SaleItemNotFoundException ex , HttpServletRequest request
    ){
        MyErrorResponse myErrorResponse = new MyErrorResponse(
                HttpStatus.NOT_FOUND.value() , "Not Found", ex.getMessage() , request.getRequestURI()
        );
        return ResponseEntity.status(myErrorResponse.getStatus()).body(myErrorResponse);
    }

    @ExceptionHandler(BrandNotFoundException.class)
    public ResponseEntity<MyErrorResponse> handleBrandNotFoundException(
            BrandNotFoundException ex , HttpServletRequest request
    ){
        MyErrorResponse myErrorResponse = new MyErrorResponse(
                HttpStatus.NOT_FOUND.value() , "Not Found", ex.getMessage() , request.getRequestURI()
        );
        return ResponseEntity.status(myErrorResponse.getStatus()).body(myErrorResponse);
    }
    @ExceptionHandler(DuplicateBrandException.class)
    public ResponseEntity<MyErrorResponse> handleDuplicateBrandException(
            DuplicateBrandException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(InvalidBrandException.class)
    public ResponseEntity<MyErrorResponse> handleInvalidBrandDataException(
            InvalidBrandException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<MyErrorResponse> handleBadRequestException(
            BadRequestException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<MyErrorResponse> handleBadCredentialsException(
            org.springframework.security.authentication.BadCredentialsException ex,
            HttpServletRequest request) {
        return buildErrorResponse(new Exception("Email or Password is incorrect."), HttpStatus.UNAUTHORIZED, request);
    }

    //อันนี้แบบ ตาม requirement
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<MyErrorResponse> handleValidationExceptions(
//            MethodArgumentNotValidException ex, HttpServletRequest request) {
//
//        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
//                .map(error -> error.getDefaultMessage())
//                .findFirst()
//                .orElse("Invalid input.");
//
//        return buildErrorResponse(new Exception(errorMessage), HttpStatus.BAD_REQUEST, request);
//    }


    //อันนี้แบบ ตาม exel test
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MyErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        String field = ex.getBindingResult().getFieldErrors().get(0).getField();
        String message = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();

        HttpStatus status = HttpStatus.BAD_REQUEST;

        if ("password".equals(field)) {
            status = HttpStatus.UNAUTHORIZED;
        }

        return buildErrorResponse(new Exception(message), status, request);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<MyErrorResponse> handleUnauthorizedException(
            UnauthorizedException ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MyErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
    @ExceptionHandler(BrandhasSaleItemException.class)
    public ResponseEntity<MyErrorResponse> handleBrandhasSaleItemException(
            Exception ex, HttpServletRequest request) {
        return buildErrorResponse(ex, HttpStatus.BAD_REQUEST, request);
    }

    private ResponseEntity<MyErrorResponse> buildErrorResponse(
            Exception ex, HttpStatus status, HttpServletRequest request) {
        MyErrorResponse myErrorResponse = new MyErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(myErrorResponse);
    }


}
