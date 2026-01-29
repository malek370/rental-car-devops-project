package com.example.carrental.dto;

import com.example.carrental.entity.Car.CarStatus;
import lombok.Data;

@Data
public class CarDTO {
    private Long id;
    private String brand;
    private String model;
    private int year;
    private double pricePerDay;
    private CarStatus status;
}
