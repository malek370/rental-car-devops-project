package com.example.carrental.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarNotAvailableExceptionTest {

    @Test
    @DisplayName("Should create exception with message")
    void constructor_ShouldCreateExceptionWithMessage() {
        String message = "Car is already reserved for the selected dates";
        
        CarNotAvailableException exception = new CarNotAvailableException(message);
        
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    @DisplayName("Should be throwable")
    void exception_ShouldBeThrowable() {
        String message = "Car not available";
        
        assertThatThrownBy(() -> {
            throw new CarNotAvailableException(message);
        })
                .isInstanceOf(CarNotAvailableException.class)
                .isInstanceOf(RuntimeException.class)
                .hasMessage(message);
    }

    @Test
    @DisplayName("Should work with different messages")
    void constructor_ShouldWorkWithDifferentMessages() {
        CarNotAvailableException exception1 = new CarNotAvailableException("Car is under maintenance");
        CarNotAvailableException exception2 = new CarNotAvailableException("Car is reserved");
        
        assertThat(exception1.getMessage()).isEqualTo("Car is under maintenance");
        assertThat(exception2.getMessage()).isEqualTo("Car is reserved");
    }
}
