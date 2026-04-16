package com.collegeeventsystem.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        return buildErrorResponse(request, HttpStatus.NOT_FOUND, "Resource not found", exception.getMessage());
    }

    @ExceptionHandler({BusinessException.class, BindException.class, MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public Object handleBadRequest(Exception exception, HttpServletRequest request) {
        String message = exception.getMessage();
        if (exception instanceof BindException bindException && bindException.getBindingResult().hasFieldErrors()) {
            message = bindException.getBindingResult().getFieldErrors().getFirst().getDefaultMessage();
        }
        if (exception instanceof MethodArgumentNotValidException validationException
                && validationException.getBindingResult().hasFieldErrors()) {
            message = validationException.getBindingResult().getFieldErrors().getFirst().getDefaultMessage();
        }
        return buildErrorResponse(request, HttpStatus.BAD_REQUEST, "Request validation failed", message);
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneric(Exception exception, HttpServletRequest request) {
        return buildErrorResponse(
                request,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong",
                "An unexpected error occurred while processing your request."
        );
    }

    private Object buildErrorResponse(HttpServletRequest request, HttpStatus status, String title, String message) {
        if (request.getRequestURI().startsWith("/api/")) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("timestamp", LocalDateTime.now().toString());
            body.put("status", status.value());
            body.put("error", title);
            body.put("message", message);
            body.put("path", request.getRequestURI());
            return ResponseEntity.status(status).body(body);
        }

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.setStatus(status);
        modelAndView.addObject("statusCode", status.value());
        modelAndView.addObject("errorTitle", title);
        modelAndView.addObject("errorMessage", message);
        return modelAndView;
    }
}
