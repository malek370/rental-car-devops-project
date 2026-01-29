package com.example.carrental.service;

import com.example.carrental.dto.CarDTO;
import com.example.carrental.dto.CustomerDTO;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public ReservationResponseDTO createReservation(ReservationRequestDTO request) {
        // Validate dates
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        // Find Car
        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new ResourceNotFoundException("Car not found"));

        // Find Customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        // Check if car is already reserved
        List<Reservation> overlapping = reservationRepository.findOverlappingReservations(
                car.getId(), request.getStartDate(), request.getEndDate());

        if (!overlapping.isEmpty()) {
            throw new CarNotAvailableException("Car is already reserved for the selected dates");
        }

        // Calculate total price
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1; // inclusive
        if (days < 1)
            days = 1; // safe guard
        double totalPrice = days * car.getPricePerDay();

        Reservation reservation = new Reservation();
        reservation.setCar(car);
        reservation.setCustomer(customer);
        reservation.setStartDate(request.getStartDate());
        reservation.setEndDate(request.getEndDate());
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(Reservation.ReservationStatus.CONFIRMED); // Auto confirm for now

        Reservation saved = reservationRepository.save(reservation);
        return mapToDTO(saved);
    }

    public List<ReservationResponseDTO> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ReservationResponseDTO mapToDTO(Reservation reservation) {
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setId(reservation.getId());

        CarDTO carDTO = new CarDTO();
        carDTO.setId(reservation.getCar().getId());
        carDTO.setBrand(reservation.getCar().getBrand());
        carDTO.setModel(reservation.getCar().getModel());
        carDTO.setPricePerDay(reservation.getCar().getPricePerDay());
        dto.setCar(carDTO);

        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setId(reservation.getCustomer().getId());
        customerDTO.setFullName(reservation.getCustomer().getFullName());
        customerDTO.setEmail(reservation.getCustomer().getEmail());
        dto.setCustomer(customerDTO);

        dto.setStartDate(reservation.getStartDate());
        dto.setEndDate(reservation.getEndDate());
        dto.setTotalPrice(reservation.getTotalPrice());
        dto.setStatus(reservation.getStatus());
        return dto;
    }
}
