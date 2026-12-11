package com.carrental.repository;

import com.carrental.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Two date ranges clash when: start1 <= end2 AND start2 <= end1
    @Query("""
            SELECT COUNT(b) FROM Booking b
            WHERE b.car.id = :carId
            AND b.status = com.carrental.model.BookingStatus.BOOKED
            AND b.startDate <= :end AND b.endDate >= :start
            """)
    long countOverlaps(@Param("carId") Long carId,
                       @Param("start") LocalDate start,
                       @Param("end") LocalDate end);

    List<Booking> findByCustomerEmailOrderByStartDateDesc(String email);
}
