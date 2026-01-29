package com.example.carrental.service;

import com.example.carrental.dto.CarDTO;
import com.example.carrental.entity.Car;
import com.example.carrental.exception.ResourceNotFoundException;
import com.example.carrental.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    private Car car;
    private CarDTO carDTO;

    @BeforeEach
    void setUp() {
        car = new Car();
        car.setId(1L);
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setYear(2023);
        car.setPricePerDay(50.0);
        car.setStatus(Car.CarStatus.AVAILABLE);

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
    void getAllCars_ShouldReturnAllCars() {
        Car car2 = new Car();
        car2.setId(2L);
        car2.setBrand("Honda");
        car2.setModel("Civic");
        car2.setYear(2022);
        car2.setPricePerDay(45.0);
        car2.setStatus(Car.CarStatus.AVAILABLE);

        when(carRepository.findAll()).thenReturn(Arrays.asList(car, car2));

        List<CarDTO> result = carService.getAllCars();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getBrand()).isEqualTo("Toyota");
        assertThat(result.get(1).getBrand()).isEqualTo("Honda");
        verify(carRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no cars exist")
    void getAllCars_ShouldReturnEmptyList_WhenNoCarsExist() {
        when(carRepository.findAll()).thenReturn(List.of());

        List<CarDTO> result = carService.getAllCars();

        assertThat(result).isEmpty();
        verify(carRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return car by id")
    void getCarById_ShouldReturnCar_WhenCarExists() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        CarDTO result = carService.getCarById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getBrand()).isEqualTo("Toyota");
        assertThat(result.getModel()).isEqualTo("Camry");
        verify(carRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when car not found")
    void getCarById_ShouldThrowException_WhenCarNotFound() {
        when(carRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.getCarById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: 99");

        verify(carRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should create a new car with AVAILABLE status")
    void createCar_ShouldCreateCarWithAvailableStatus() {
        CarDTO inputDTO = new CarDTO();
        inputDTO.setBrand("Ford");
        inputDTO.setModel("Focus");
        inputDTO.setYear(2024);
        inputDTO.setPricePerDay(55.0);

        Car savedCar = new Car();
        savedCar.setId(1L);
        savedCar.setBrand("Ford");
        savedCar.setModel("Focus");
        savedCar.setYear(2024);
        savedCar.setPricePerDay(55.0);
        savedCar.setStatus(Car.CarStatus.AVAILABLE);

        when(carRepository.save(any(Car.class))).thenReturn(savedCar);

        CarDTO result = carService.createCar(inputDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getBrand()).isEqualTo("Ford");
        assertThat(result.getStatus()).isEqualTo(Car.CarStatus.AVAILABLE);
        verify(carRepository, times(1)).save(any(Car.class));
    }

    @Test
    @DisplayName("Should update an existing car")
    void updateCar_ShouldUpdateCar_WhenCarExists() {
        CarDTO updateDTO = new CarDTO();
        updateDTO.setBrand("Toyota");
        updateDTO.setModel("Corolla");
        updateDTO.setYear(2024);
        updateDTO.setPricePerDay(60.0);
        updateDTO.setStatus(Car.CarStatus.RENTED);

        Car updatedCar = new Car();
        updatedCar.setId(1L);
        updatedCar.setBrand("Toyota");
        updatedCar.setModel("Corolla");
        updatedCar.setYear(2024);
        updatedCar.setPricePerDay(60.0);
        updatedCar.setStatus(Car.CarStatus.RENTED);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenReturn(updatedCar);

        CarDTO result = carService.updateCar(1L, updateDTO);

        assertThat(result).isNotNull();
        assertThat(result.getModel()).isEqualTo("Corolla");
        assertThat(result.getPricePerDay()).isEqualTo(60.0);
        assertThat(result.getStatus()).isEqualTo(Car.CarStatus.RENTED);
        verify(carRepository, times(1)).findById(1L);
        verify(carRepository, times(1)).save(any(Car.class));
    }

    @Test
    @DisplayName("Should update car without changing status when status is null")
    void updateCar_ShouldNotChangeStatus_WhenStatusIsNull() {
        CarDTO updateDTO = new CarDTO();
        updateDTO.setBrand("Toyota");
        updateDTO.setModel("Corolla");
        updateDTO.setYear(2024);
        updateDTO.setPricePerDay(60.0);
        updateDTO.setStatus(null);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(carRepository.save(any(Car.class))).thenReturn(car);

        CarDTO result = carService.updateCar(1L, updateDTO);

        assertThat(result).isNotNull();
        verify(carRepository, times(1)).save(any(Car.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent car")
    void updateCar_ShouldThrowException_WhenCarNotFound() {
        when(carRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carService.updateCar(99L, carDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: 99");

        verify(carRepository, times(1)).findById(99L);
        verify(carRepository, never()).save(any(Car.class));
    }

    @Test
    @DisplayName("Should delete a car")
    void deleteCar_ShouldDeleteCar_WhenCarExists() {
        when(carRepository.existsById(1L)).thenReturn(true);
        doNothing().when(carRepository).deleteById(1L);

        carService.deleteCar(1L);

        verify(carRepository, times(1)).existsById(1L);
        verify(carRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent car")
    void deleteCar_ShouldThrowException_WhenCarNotFound() {
        when(carRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> carService.deleteCar(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Car not found with id: 99");

        verify(carRepository, times(1)).existsById(99L);
        verify(carRepository, never()).deleteById(any());
    }
}
