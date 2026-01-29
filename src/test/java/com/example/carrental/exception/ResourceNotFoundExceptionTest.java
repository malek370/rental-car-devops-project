package com.example.carrental.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("Should create exception with message")
    void constructor_ShouldCreateExceptionWithMessage() {
        String message = "Car not found with id: 1";
        
        ResourceNotFoundException exception = new ResourceNotFoundException(message);
        
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    @DisplayName("Should be throwable")
    void exception_ShouldBeThrowable() {
        String message = "Resource not found";
        
        assertThatThrownBy(() -> {
            throw new ResourceNotFoundException(message);
        })
                .isInstanceOf(ResourceNotFoundException.class)
                .isInstanceOf(RuntimeException.class)
                .hasMessage(message);
    }

    @Test
    @DisplayName("Should work with different messages")
    void constructor_ShouldWorkWithDifferentMessages() {
        ResourceNotFoundException carException = new ResourceNotFoundException("Car not found");
        ResourceNotFoundException customerException = new ResourceNotFoundException("Customer not found");
        
        assertThat(carException.getMessage()).isEqualTo("Car not found");
        assertThat(customerException.getMessage()).isEqualTo("Customer not found");
    }
}
