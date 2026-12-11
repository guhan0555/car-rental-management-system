package com.carrental.repository;

import com.carrental.model.Car;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {

    // Locks the car row until the transaction ends -> prevents two parallel bookings
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Car c WHERE c.id = :id")
    Optional<Car> findByIdForUpdate(@Param("id") Long id);

    // AVAILABLE cars that have NO booked reservation overlapping [start, end]
    @Query("""
            SELECT c FROM Car c
            WHERE c.status = com.carrental.model.CarStatus.AVAILABLE
            AND c.id NOT IN (
                SELECT b.car.id FROM Booking b
                WHERE b.status = com.carrental.model.BookingStatus.BOOKED
                AND b.startDate <= :end AND b.endDate >= :start)
            """)
    List<Car> findAvailable(@Param("start") LocalDate start, @Param("end") LocalDate end);

    // AVAILABLE cars that ran too many km since the last service
    @Query("""
            SELECT c FROM Car c
            WHERE c.status = com.carrental.model.CarStatus.AVAILABLE
            AND (c.odometerKm - c.lastServiceKm) >= :limit
            """)
    List<Car> findDueForService(@Param("limit") int limit);
}
