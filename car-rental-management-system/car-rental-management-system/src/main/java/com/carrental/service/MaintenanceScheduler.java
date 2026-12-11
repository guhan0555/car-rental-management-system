package com.carrental.service;

import com.carrental.model.CarStatus;
import com.carrental.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class MaintenanceScheduler {

    private static final int SERVICE_INTERVAL_KM = 5000;

    private final CarRepository carRepository;

    /** Runs every night at 1 AM (second minute hour day month weekday). */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void flagCarsDueForService() {
        carRepository.findDueForService(SERVICE_INTERVAL_KM)
                .forEach(car -> car.setStatus(CarStatus.UNDER_MAINTENANCE));
        // No save() needed: changes to managed entities are flushed when the transaction commits.
    }
}
