package com.iare.weather;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<Map<String, Object>> handleHttpClientException(HttpClientErrorException ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        int status = ex.getStatusCode().value();
        errorResponse.put("status", status);
        
        if (status == 401 || status == 403) {
            errorResponse.put("error", "API Authentication Error");
            errorResponse.put("message", "Invalid API Key or Forbidden access (CheckWX/OpenWeather).");
        } else {
            errorResponse.put("error", "API Error");
            errorResponse.put("message", ex.getResponseBodyAsString());
        }
        
        return new ResponseEntity<>(errorResponse, ex.getStatusCode());
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorResponse.put("error", "Internal Server Error");
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
