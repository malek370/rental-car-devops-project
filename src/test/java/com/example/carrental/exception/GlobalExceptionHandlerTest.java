package com.example.carrental.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should handle ResourceNotFoundException")
    void handleResourceNotFound_ShouldReturnNotFoundStatus() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Car not found with id: 1");

        ResponseEntity<String> response = exceptionHandler.handleResourceNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Car not found with id: 1");
    }

    @Test
    @DisplayName("Should handle CarNotAvailableException")
    void handleCarNotAvailable_ShouldReturnBadRequestStatus() {
        CarNotAvailableException ex = new CarNotAvailableException("Car is already reserved");

        ResponseEntity<String> response = exceptionHandler.handleCarNotAvailable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Car is already reserved");
    }

    @Test
    @DisplayName("Should handle MethodArgumentNotValidException")
    void handleValidationExceptions_ShouldReturnBadRequestWithErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError1 = new FieldError("carDTO", "brand", "Brand is required");
        FieldError fieldError2 = new FieldError("carDTO", "year", "Year must be valid");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError1, fieldError2));

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).containsKey("brand");
        assertThat(response.getBody()).containsKey("year");
        assertThat(response.getBody().get("brand")).isEqualTo("Brand is required");
        assertThat(response.getBody().get("year")).isEqualTo("Year must be valid");
    }

    @Test
    @DisplayName("Should handle generic Exception")
    void handleGlobalException_ShouldReturnInternalServerError() {
        Exception ex = new Exception("Unexpected error occurred");

        ResponseEntity<String> response = exceptionHandler.handleGlobalException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("An error occurred: Unexpected error occurred");
    }

    @Test
    @DisplayName("Should handle empty validation errors")
    void handleValidationExceptions_ShouldReturnEmptyMap_WhenNoFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).isEmpty();
    }
}
