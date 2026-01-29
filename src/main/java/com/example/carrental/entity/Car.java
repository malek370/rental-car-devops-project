package com.example.carrental.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cars")
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @Min(value = 1900, message = "Year must be valid")
    private int year;

    @Min(value = 1, message = "Price per day must be at least 1")
    private double pricePerDay;

    @Enumerated(EnumType.STRING)
    private CarStatus status;

    public enum CarStatus {
        AVAILABLE,
        RENTED
    }
}
