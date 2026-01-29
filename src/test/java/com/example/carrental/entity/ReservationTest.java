package com.example.carrental.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationTest {

    private Reservation reservation;
    private Car car;
    private Customer customer;

    @BeforeEach
    void setUp() {
        reservation = new Reservation();
        
        car = new Car();
        car.setId(1L);
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setYear(2023);
        car.setPricePerDay(50.0);
        car.setStatus(Car.CarStatus.AVAILABLE);

        customer = new Customer();
        customer.setId(1L);
        customer.setFullName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("123-456-7890");
    }

    @Test
    @DisplayName("Should create reservation with no-args constructor")
    void noArgsConstructor_ShouldCreateReservation() {
        Reservation newReservation = new Reservation();
        
        assertThat(newReservation).isNotNull();
        assertThat(newReservation.getId()).isNull();
        assertThat(newReservation.getCar()).isNull();
    }

    @Test
    @DisplayName("Should create reservation with all-args constructor")
    void allArgsConstructor_ShouldCreateReservationWithAllFields() {
        LocalDate startDate = LocalDate.of(2026, 2, 1);
        LocalDate endDate = LocalDate.of(2026, 2, 5);
        
        Reservation newReservation = new Reservation(
                1L, car, customer, startDate, endDate, 250.0, Reservation.ReservationStatus.CONFIRMED
        );
        
        assertThat(newReservation.getId()).isEqualTo(1L);
        assertThat(newReservation.getCar()).isEqualTo(car);
        assertThat(newReservation.getCustomer()).isEqualTo(customer);
        assertThat(newReservation.getStartDate()).isEqualTo(startDate);
        assertThat(newReservation.getEndDate()).isEqualTo(endDate);
        assertThat(newReservation.getTotalPrice()).isEqualTo(250.0);
        assertThat(newReservation.getStatus()).isEqualTo(Reservation.ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Should set and get id")
    void setAndGetId_ShouldWork() {
        reservation.setId(1L);
        
        assertThat(reservation.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should set and get car")
    void setAndGetCar_ShouldWork() {
        reservation.setCar(car);
        
        assertThat(reservation.getCar()).isEqualTo(car);
        assertThat(reservation.getCar().getBrand()).isEqualTo("Toyota");
    }

    @Test
    @DisplayName("Should set and get customer")
    void setAndGetCustomer_ShouldWork() {
        reservation.setCustomer(customer);
        
        assertThat(reservation.getCustomer()).isEqualTo(customer);
        assertThat(reservation.getCustomer().getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should set and get start date")
    void setAndGetStartDate_ShouldWork() {
        LocalDate startDate = LocalDate.of(2026, 2, 1);
        reservation.setStartDate(startDate);
        
        assertThat(reservation.getStartDate()).isEqualTo(startDate);
    }

    @Test
    @DisplayName("Should set and get end date")
    void setAndGetEndDate_ShouldWork() {
        LocalDate endDate = LocalDate.of(2026, 2, 5);
        reservation.setEndDate(endDate);
        
        assertThat(reservation.getEndDate()).isEqualTo(endDate);
    }

    @Test
    @DisplayName("Should set and get total price")
    void setAndGetTotalPrice_ShouldWork() {
        reservation.setTotalPrice(250.0);
        
        assertThat(reservation.getTotalPrice()).isEqualTo(250.0);
    }

    @Test
    @DisplayName("Should set and get status")
    void setAndGetStatus_ShouldWork() {
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);
        
        assertThat(reservation.getStatus()).isEqualTo(Reservation.ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Should have PENDING, CONFIRMED, and CANCELLED status values")
    void reservationStatus_ShouldHaveCorrectValues() {
        assertThat(Reservation.ReservationStatus.values()).containsExactly(
                Reservation.ReservationStatus.PENDING,
                Reservation.ReservationStatus.CONFIRMED,
                Reservation.ReservationStatus.CANCELLED
        );
    }

    @Test
    @DisplayName("Should implement equals correctly")
    void equals_ShouldWorkCorrectly() {
        LocalDate startDate = LocalDate.of(2026, 2, 1);
        LocalDate endDate = LocalDate.of(2026, 2, 5);
        
        Reservation reservation1 = new Reservation(1L, car, customer, startDate, endDate, 250.0, 
                Reservation.ReservationStatus.CONFIRMED);
        Reservation reservation2 = new Reservation(1L, car, customer, startDate, endDate, 250.0, 
                Reservation.ReservationStatus.CONFIRMED);
        Reservation reservation3 = new Reservation(2L, car, customer, startDate, endDate, 300.0, 
                Reservation.ReservationStatus.PENDING);
        
        assertThat(reservation1).isEqualTo(reservation2);
        assertThat(reservation1).isNotEqualTo(reservation3);
    }

    @Test
    @DisplayName("Should implement hashCode correctly")
    void hashCode_ShouldWorkCorrectly() {
        LocalDate startDate = LocalDate.of(2026, 2, 1);
        LocalDate endDate = LocalDate.of(2026, 2, 5);
        
        Reservation reservation1 = new Reservation(1L, car, customer, startDate, endDate, 250.0, 
                Reservation.ReservationStatus.CONFIRMED);
        Reservation reservation2 = new Reservation(1L, car, customer, startDate, endDate, 250.0, 
                Reservation.ReservationStatus.CONFIRMED);
        
        assertThat(reservation1.hashCode()).isEqualTo(reservation2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString correctly")
    void toString_ShouldContainAllFields() {
        reservation.setId(1L);
        reservation.setCar(car);
        reservation.setCustomer(customer);
        reservation.setStartDate(LocalDate.of(2026, 2, 1));
        reservation.setEndDate(LocalDate.of(2026, 2, 5));
        reservation.setTotalPrice(250.0);
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);
        
        String toString = reservation.toString();
        
        assertThat(toString).contains("1");
        assertThat(toString).contains("250.0");
        assertThat(toString).contains("CONFIRMED");
    }
}
