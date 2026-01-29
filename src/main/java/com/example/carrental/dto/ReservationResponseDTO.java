package com.example.carrental.dto;

import com.example.carrental.entity.Reservation.ReservationStatus;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ReservationResponseDTO {
    private Long id;
    private CarDTO car;
    private CustomerDTO customer;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalPrice;
    private ReservationStatus status;
}
