package com.example.carrental.controller;

import com.example.carrental.dto.CarDTO;
import com.example.carrental.entity.Car;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.service.CarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CarController.class)
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarService carService;

    @Autowired
    private ObjectMapper objectMapper;

    private CarDTO carDTO;

    @BeforeEach
    void setUp() {
        carDTO = new CarDTO();
        carDTO.setId(1L);
        carDTO.setBrand("Toyota");
        carDTO.setModel("Camry");
        carDTO.setYear(2023);
        carDTO.setPricePerDay(50.0);
        carDTO.setStatus(Car.CarStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Should return all cars")
    void getAllCars_ShouldReturnAllCars() throws Exception {
        CarDTO carDTO2 = new CarDTO();
        carDTO2.setId(2L);
        carDTO2.setBrand("Honda");
        carDTO2.setModel("Civic");
        carDTO2.setYear(2022);
        carDTO2.setPricePerDay(45.0);
        carDTO2.setStatus(Car.CarStatus.AVAILABLE);

        List<CarDTO> cars = Arrays.asList(carDTO, carDTO2);
        when(carService.getAllCars()).thenReturn(cars);

        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].brand", is("Toyota")))
                .andExpect(jsonPath("$[1].brand", is("Honda")));

        verify(carService, times(1)).getAllCars();
    }

    @Test
    @DisplayName("Should return car by ID")
    void getCarById_ShouldReturnCar_WhenCarExists() throws Exception {
        when(carService.getCarById(1L)).thenReturn(carDTO);

        mockMvc.perform(get("/api/cars/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.brand", is("Toyota")))
                .andExpect(jsonPath("$.model", is("Camry")));

        verify(carService, times(1)).getCarById(1L);
    }

    @Test
    @DisplayName("Should return 404 when car not found")
    void getCarById_ShouldReturn404_WhenCarNotFound() throws Exception {
        when(carService.getCarById(99L)).thenThrow(new ResourceNotFoundException("Car not found with id: 99"));

        mockMvc.perform(get("/api/cars/99"))
                .andExpect(status().isNotFound());

        verify(carService, times(1)).getCarById(99L);
    }

    @Test
    @DisplayName("Should create a new car")
    void createCar_ShouldCreateCar() throws Exception {
        CarDTO inputDTO = new CarDTO();
        inputDTO.setBrand("Ford");
        inputDTO.setModel("Focus");
        inputDTO.setYear(2024);
        inputDTO.setPricePerDay(55.0);

        CarDTO savedDTO = new CarDTO();
        savedDTO.setId(1L);
        savedDTO.setBrand("Ford");
        savedDTO.setModel("Focus");
        savedDTO.setYear(2024);
        savedDTO.setPricePerDay(55.0);
        savedDTO.setStatus(Car.CarStatus.AVAILABLE);

        when(carService.createCar(any(CarDTO.class))).thenReturn(savedDTO);

        mockMvc.perform(post("/api/cars")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.brand", is("Ford")))
                .andExpect(jsonPath("$.status", is("AVAILABLE")));

        verify(carService, times(1)).createCar(any(CarDTO.class));
    }

    @Test
    @DisplayName("Should update an existing car")
    void updateCar_ShouldUpdateCar_WhenCarExists() throws Exception {
        CarDTO updateDTO = new CarDTO();
        updateDTO.setBrand("Toyota");
        updateDTO.setModel("Corolla");
        updateDTO.setYear(2024);
        updateDTO.setPricePerDay(60.0);

        CarDTO updatedDTO = new CarDTO();
        updatedDTO.setId(1L);
        updatedDTO.setBrand("Toyota");
        updatedDTO.setModel("Corolla");
        updatedDTO.setYear(2024);
        updatedDTO.setPricePerDay(60.0);
        updatedDTO.setStatus(Car.CarStatus.AVAILABLE);

        when(carService.updateCar(eq(1L), any(CarDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/cars/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model", is("Corolla")))
                .andExpect(jsonPath("$.pricePerDay", is(60.0)));

        verify(carService, times(1)).updateCar(eq(1L), any(CarDTO.class));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent car")
    void updateCar_ShouldReturn404_WhenCarNotFound() throws Exception {
        when(carService.updateCar(eq(99L), any(CarDTO.class)))
                .thenThrow(new ResourceNotFoundException("Car not found with id: 99"));

        mockMvc.perform(put("/api/cars/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carDTO)))
                .andExpect(status().isNotFound());

        verify(carService, times(1)).updateCar(eq(99L), any(CarDTO.class));
    }

    @Test
    @DisplayName("Should delete a car")
    void deleteCar_ShouldDeleteCar_WhenCarExists() throws Exception {
        doNothing().when(carService).deleteCar(1L);

        mockMvc.perform(delete("/api/cars/1"))
                .andExpect(status().isNoContent());

        verify(carService, times(1)).deleteCar(1L);
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent car")
    void deleteCar_ShouldReturn404_WhenCarNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Car not found with id: 99"))
                .when(carService).deleteCar(99L);

        mockMvc.perform(delete("/api/cars/99"))
                .andExpect(status().isNotFound());

        verify(carService, times(1)).deleteCar(99L);
    }
}
