package com.example.carrental.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CarTest {

    private Car car;

    @BeforeEach
    void setUp() {
        car = new Car();
    }

    @Test
    @DisplayName("Should create car with no-args constructor")
    void noArgsConstructor_ShouldCreateCar() {
        Car newCar = new Car();
        
        assertThat(newCar).isNotNull();
        assertThat(newCar.getId()).isNull();
        assertThat(newCar.getBrand()).isNull();
    }

    @Test
    @DisplayName("Should create car with all-args constructor")
    void allArgsConstructor_ShouldCreateCarWithAllFields() {
        Car newCar = new Car(1L, "Toyota", "Camry", 2023, 50.0, Car.CarStatus.AVAILABLE);
        
        assertThat(newCar.getId()).isEqualTo(1L);
        assertThat(newCar.getBrand()).isEqualTo("Toyota");
        assertThat(newCar.getModel()).isEqualTo("Camry");
        assertThat(newCar.getYear()).isEqualTo(2023);
        assertThat(newCar.getPricePerDay()).isEqualTo(50.0);
        assertThat(newCar.getStatus()).isEqualTo(Car.CarStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Should set and get id")
    void setAndGetId_ShouldWork() {
        car.setId(1L);
        
        assertThat(car.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should set and get brand")
    void setAndGetBrand_ShouldWork() {
        car.setBrand("Honda");
        
        assertThat(car.getBrand()).isEqualTo("Honda");
    }

    @Test
    @DisplayName("Should set and get model")
    void setAndGetModel_ShouldWork() {
        car.setModel("Civic");
        
        assertThat(car.getModel()).isEqualTo("Civic");
    }

    @Test
    @DisplayName("Should set and get year")
    void setAndGetYear_ShouldWork() {
        car.setYear(2024);
        
        assertThat(car.getYear()).isEqualTo(2024);
    }

    @Test
    @DisplayName("Should set and get price per day")
    void setAndGetPricePerDay_ShouldWork() {
        car.setPricePerDay(75.5);
        
        assertThat(car.getPricePerDay()).isEqualTo(75.5);
    }

    @Test
    @DisplayName("Should set and get status")
    void setAndGetStatus_ShouldWork() {
        car.setStatus(Car.CarStatus.RENTED);
        
        assertThat(car.getStatus()).isEqualTo(Car.CarStatus.RENTED);
    }

    @Test
    @DisplayName("Should have AVAILABLE and RENTED status values")
    void carStatus_ShouldHaveCorrectValues() {
        assertThat(Car.CarStatus.values()).containsExactly(Car.CarStatus.AVAILABLE, Car.CarStatus.RENTED);
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void equals_ShouldWorkCorrectly() {
        Car car1 = new Car(1L, "Toyota", "Camry", 2023, 50.0, Car.CarStatus.AVAILABLE);
        Car car2 = new Car(1L, "Toyota", "Camry", 2023, 50.0, Car.CarStatus.AVAILABLE);
        Car car3 = new Car(2L, "Honda", "Civic", 2022, 45.0, Car.CarStatus.RENTED);
        
        assertThat(car1).isEqualTo(car2);
        assertThat(car1).isNotEqualTo(car3);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void hashCode_ShouldWorkCorrectly() {
        Car car1 = new Car(1L, "Toyota", "Camry", 2023, 50.0, Car.CarStatus.AVAILABLE);
        Car car2 = new Car(1L, "Toyota", "Camry", 2023, 50.0, Car.CarStatus.AVAILABLE);
        
        assertThat(car1.hashCode()).isEqualTo(car2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString correctly")
    void toString_ShouldContainAllFields() {
        car.setId(1L);
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setYear(2023);
        car.setPricePerDay(50.0);
        car.setStatus(Car.CarStatus.AVAILABLE);
        
        String toString = car.toString();
        
        assertThat(toString).contains("1");
        assertThat(toString).contains("Toyota");
        assertThat(toString).contains("Camry");
        assertThat(toString).contains("2023");
        assertThat(toString).contains("50.0");
        assertThat(toString).contains("AVAILABLE");
    }
}
