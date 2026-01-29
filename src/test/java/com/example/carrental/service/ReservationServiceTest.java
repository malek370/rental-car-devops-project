package com.example.carrental.service;

import com.example.carrental.dto.ReservationRequestDTO;
import com.example.carrental.dto.ReservationResponseDTO;
import com.example.carrental.entity.Car;
import com.example.carrental.entity.Customer;
import com.example.carrental.entity.Reservation;
import com.example.carrental.exception.CarNotAvailableException;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Car car;
    private Customer customer;
    private Reservation reservation;
    private ReservationRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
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

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCar(car);
        reservation.setCustomer(customer);
        reservation.setStartDate(LocalDate.of(2026, 2, 1));
        reservation.setEndDate(LocalDate.of(2026, 2, 5));
        reservation.setTotalPrice(250.0); // 5 days * 50.0
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED);

        requestDTO = new ReservationRequestDTO();
        requestDTO.setCarId(1L);
        requestDTO.setCustomerId(1L);
        requestDTO.setStartDate(LocalDate.of(2026, 2, 1));
        requestDTO.setEndDate(LocalDate.of(2026, 2, 5));
    }

    @Test
    @DisplayName("Should create reservation successfully")
    void createReservation_ShouldCreateReservation_WhenCarIsAvailable() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO result = reservationService.createReservation(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCar().getBrand()).isEqualTo("Toyota");
        assertThat(result.getCustomer().getFullName()).isEqualTo("John Doe");
        assertThat(result.getTotalPrice()).isEqualTo(250.0);
        assertThat(result.getStatus()).isEqualTo(Reservation.ReservationStatus.CONFIRMED);
        
        verify(carRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).findById(1L);
        verify(reservationRepository, times(1)).findOverlappingReservations(eq(1L), any(), any());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should calculate total price correctly for multiple days")
    void createReservation_ShouldCalculateTotalPriceCorrectly() {
        // 5 days: Feb 1 to Feb 5 inclusive = 5 days * 50 = 250
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation savedReservation = invocation.getArgument(0);
            savedReservation.setId(1L);
            return savedReservation;
        });

        ReservationResponseDTO result = reservationService.createReservation(requestDTO);

        assertThat(result.getTotalPrice()).isEqualTo(250.0); // 5 days * 50
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when start date is after end date")
    void createReservation_ShouldThrowException_WhenStartDateAfterEndDate() {
        requestDTO.setStartDate(LocalDate.of(2026, 2, 10));
        requestDTO.setEndDate(LocalDate.of(2026, 2, 5));

        assertThatThrownBy(() -> reservationService.createReservation(requestDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be before end date");

        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when car not found")
    void createReservation_ShouldThrowException_WhenCarNotFound() {
        when(carRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(requestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Car not found");

        verify(carRepository, times(1)).findById(1L);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer not found")
    void createReservation_ShouldThrowException_WhenCustomerNotFound() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(requestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Customer not found");

        verify(carRepository, times(1)).findById(1L);
        verify(customerRepository, times(1)).findById(1L);
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should throw CarNotAvailableException when car is already reserved")
    void createReservation_ShouldThrowException_WhenCarAlreadyReserved() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any()))
                .thenReturn(List.of(reservation));

        assertThatThrownBy(() -> reservationService.createReservation(requestDTO))
                .isInstanceOf(CarNotAvailableException.class)
                .hasMessage("Car is already reserved for the selected dates");

        verify(reservationRepository, times(1)).findOverlappingReservations(eq(1L), any(), any());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    @DisplayName("Should return all reservations")
    void getAllReservations_ShouldReturnAllReservations() {
        Reservation reservation2 = new Reservation();
        reservation2.setId(2L);
        reservation2.setCar(car);
        reservation2.setCustomer(customer);
        reservation2.setStartDate(LocalDate.of(2026, 3, 1));
        reservation2.setEndDate(LocalDate.of(2026, 3, 3));
        reservation2.setTotalPrice(150.0);
        reservation2.setStatus(Reservation.ReservationStatus.CONFIRMED);

        when(reservationRepository.findAll()).thenReturn(Arrays.asList(reservation, reservation2));

        List<ReservationResponseDTO> result = reservationService.getAllReservations();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no reservations exist")
    void getAllReservations_ShouldReturnEmptyList_WhenNoReservationsExist() {
        when(reservationRepository.findAll()).thenReturn(Collections.emptyList());

        List<ReservationResponseDTO> result = reservationService.getAllReservations();

        assertThat(result).isEmpty();
        verify(reservationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should create reservation for single day")
    void createReservation_ShouldCalculatePriceForSingleDay() {
        requestDTO.setStartDate(LocalDate.of(2026, 2, 1));
        requestDTO.setEndDate(LocalDate.of(2026, 2, 1)); // Same day

        Reservation singleDayReservation = new Reservation();
        singleDayReservation.setId(1L);
        singleDayReservation.setCar(car);
        singleDayReservation.setCustomer(customer);
        singleDayReservation.setStartDate(LocalDate.of(2026, 2, 1));
        singleDayReservation.setEndDate(LocalDate.of(2026, 2, 1));
        singleDayReservation.setTotalPrice(50.0); // 1 day
        singleDayReservation.setStatus(Reservation.ReservationStatus.CONFIRMED);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(singleDayReservation);

        ReservationResponseDTO result = reservationService.createReservation(requestDTO);

        assertThat(result.getTotalPrice()).isEqualTo(50.0); // 1 day * 50
    }

    @Test
    @DisplayName("Should map reservation to DTO correctly")
    void createReservation_ShouldMapToDTOCorrectly() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reservationRepository.findOverlappingReservations(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        ReservationResponseDTO result = reservationService.createReservation(requestDTO);

        assertThat(result.getCar()).isNotNull();
        assertThat(result.getCar().getId()).isEqualTo(1L);
        assertThat(result.getCar().getBrand()).isEqualTo("Toyota");
        assertThat(result.getCar().getModel()).isEqualTo("Camry");
        assertThat(result.getCar().getPricePerDay()).isEqualTo(50.0);

        assertThat(result.getCustomer()).isNotNull();
        assertThat(result.getCustomer().getId()).isEqualTo(1L);
        assertThat(result.getCustomer().getFullName()).isEqualTo("John Doe");
        assertThat(result.getCustomer().getEmail()).isEqualTo("john.doe@example.com");

        assertThat(result.getStartDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(result.getEndDate()).isEqualTo(LocalDate.of(2026, 2, 5));
    }
}
