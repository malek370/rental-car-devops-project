package com.example.carrental.controller;

import com.example.carrental.dto.CarDTO;
import com.example.carrental.dto.CustomerDTO;
import com.example.carrental.dto.ReservationRequestDTO;
import com.example.carrental.dto.ReservationResponseDTO;
import com.example.carrental.entity.Reservation;
import com.example.carrental.exception.CarNotAvailableException;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.service.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    private ObjectMapper objectMapper;

    private ReservationRequestDTO requestDTO;
    private ReservationResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        requestDTO = new ReservationRequestDTO();
        requestDTO.setCarId(1L);
        requestDTO.setCustomerId(1L);
        requestDTO.setStartDate(LocalDate.of(2026, 2, 1));
        requestDTO.setEndDate(LocalDate.of(2026, 2, 5));

        CarDTO carDTO = new CarDTO();
        carDTO.setId(1L);
        carDTO.setBrand("Toyota");
        carDTO.setModel("Camry");
        carDTO.setPricePerDay(50.0);

        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setId(1L);
        customerDTO.setFullName("John Doe");
        customerDTO.setEmail("john.doe@example.com");

        responseDTO = new ReservationResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setCar(carDTO);
        responseDTO.setCustomer(customerDTO);
        responseDTO.setStartDate(LocalDate.of(2026, 2, 1));
        responseDTO.setEndDate(LocalDate.of(2026, 2, 5));
        responseDTO.setTotalPrice(250.0);
        responseDTO.setStatus(Reservation.ReservationStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Should create a reservation successfully")
    void createReservation_ShouldCreateReservation() throws Exception {
        when(reservationService.createReservation(any(ReservationRequestDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.car.brand", is("Toyota")))
                .andExpect(jsonPath("$.customer.fullName", is("John Doe")))
                .andExpect(jsonPath("$.totalPrice", is(250.0)))
                .andExpect(jsonPath("$.status", is("CONFIRMED")));

        verify(reservationService, times(1)).createReservation(any(ReservationRequestDTO.class));
    }

    @Test
    @DisplayName("Should return 404 when car not found")
    void createReservation_ShouldReturn404_WhenCarNotFound() throws Exception {
        when(reservationService.createReservation(any(ReservationRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Car not found"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound());

        verify(reservationService, times(1)).createReservation(any(ReservationRequestDTO.class));
    }

    @Test
    @DisplayName("Should return 404 when customer not found")
    void createReservation_ShouldReturn404_WhenCustomerNotFound() throws Exception {
        when(reservationService.createReservation(any(ReservationRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Customer not found"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isNotFound());

        verify(reservationService, times(1)).createReservation(any(ReservationRequestDTO.class));
    }

    @Test
    @DisplayName("Should return 400 when car is not available")
    void createReservation_ShouldReturn400_WhenCarNotAvailable() throws Exception {
        when(reservationService.createReservation(any(ReservationRequestDTO.class)))
                .thenThrow(new CarNotAvailableException("Car is already reserved for the selected dates"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest());

        verify(reservationService, times(1)).createReservation(any(ReservationRequestDTO.class));
    }

    @Test
    @DisplayName("Should return all reservations")
    void getAllReservations_ShouldReturnAllReservations() throws Exception {
        ReservationResponseDTO responseDTO2 = new ReservationResponseDTO();
        responseDTO2.setId(2L);
        responseDTO2.setCar(responseDTO.getCar());
        responseDTO2.setCustomer(responseDTO.getCustomer());
        responseDTO2.setStartDate(LocalDate.of(2026, 3, 1));
        responseDTO2.setEndDate(LocalDate.of(2026, 3, 3));
        responseDTO2.setTotalPrice(150.0);
        responseDTO2.setStatus(Reservation.ReservationStatus.CONFIRMED);

        List<ReservationResponseDTO> reservations = Arrays.asList(responseDTO, responseDTO2);
        when(reservationService.getAllReservations()).thenReturn(reservations);

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[1].id", is(2)));

        verify(reservationService, times(1)).getAllReservations();
    }

    @Test
    @DisplayName("Should return empty list when no reservations exist")
    void getAllReservations_ShouldReturnEmptyList_WhenNoReservationsExist() throws Exception {
        when(reservationService.getAllReservations()).thenReturn(List.of());

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));

        verify(reservationService, times(1)).getAllReservations();
    }
}
