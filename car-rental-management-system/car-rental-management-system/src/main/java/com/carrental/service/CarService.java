package com.carrental.service;

import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.Car;
import com.carrental.model.CarCategory;
import com.carrental.model.CarStatus;
import com.carrental.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;

    public List<Car> findAll() {
        return carRepository.findAll();
    }

    public List<Car> findAvailable(LocalDate start, LocalDate end, CarCategory category) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
        return carRepository.findAvailable(start, end).stream()
                .filter(c -> category == null || c.getCategory() == category)
                .toList();
    }

    public Car create(Car car) {
        car.setId(null);
        return carRepository.save(car);
    }

    public Car update(Long id, Car in) {
        Car car = get(id);
        car.setBrand(in.getBrand());
        car.setModel(in.getModel());
        car.setRegistrationNumber(in.getRegistrationNumber());
        car.setCategory(in.getCategory());
        car.setPricePerDay(in.getPricePerDay());
        return carRepository.save(car);
    }

    /** Soft delete: old bookings still reference this car, so we retire it instead of removing the row. */
    public void retire(Long id) {
        Car car = get(id);
        car.setStatus(CarStatus.RETIRED);
        carRepository.save(car);
    }

    public Car markServiced(Long id) {
        Car car = get(id);
        car.setLastServiceKm(car.getOdometerKm());
        car.setStatus(CarStatus.AVAILABLE);
        return carRepository.save(car);
    }

    private Car get(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + id));
    }
}
