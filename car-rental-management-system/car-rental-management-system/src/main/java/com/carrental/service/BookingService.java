package com.carrental.service;

import com.carrental.dto.BookingRequest;
import com.carrental.dto.ReturnRequest;
import com.carrental.exception.ConflictException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.model.*;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final int SERVICE_INTERVAL_KM = 5000;

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final PricingService pricingService;

    @Transactional
    public Booking createBooking(BookingRequest req, String email) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
        AppUser customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 1. Lock the car row so two parallel requests cannot both pass the overlap check
        Car car = carRepository.findByIdForUpdate(req.carId())
                .orElseThrow(() -> new ResourceNotFoundException("Car not found: " + req.carId()));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new ConflictException("Car is not available for rent");
        }
        // 2. Overlap check
        if (bookingRepository.countOverlaps(car.getId(), req.startDate(), req.endDate()) > 0) {
            throw new ConflictException("Car is already booked for these dates");
        }
        // 3. Price it and save
        Booking booking = new Booking();
        booking.setCar(car);
        booking.setCustomer(customer);
        booking.setStartDate(req.startDate());
        booking.setEndDate(req.endDate());
        booking.setTotalPrice(pricingService.calculateRent(car, req.startDate(), req.endDate()));
        booking.setDepositAmount(pricingService.calculateDeposit(car));
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking returnCar(Long bookingId, ReturnRequest req) {
        Booking booking = findBooking(bookingId);
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new ConflictException("Only BOOKED bookings can be returned");
        }
        Car car = booking.getCar();
        if (req.odometerKm() < car.getOdometerKm()) {
            throw new IllegalArgumentException("Odometer cannot be lower than the previous reading");
        }
        booking.setActualReturnDate(req.actualReturnDate());
        booking.setPenalty(pricingService.calculatePenalty(car, booking.getEndDate(),
                req.actualReturnDate()));
        booking.setStatus(BookingStatus.COMPLETED);

        car.setOdometerKm(req.odometerKm());
        if (car.getOdometerKm() - car.getLastServiceKm() >= SERVICE_INTERVAL_KM) {
            car.setStatus(CarStatus.UNDER_MAINTENANCE);
        }
        carRepository.save(car);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancel(Long bookingId, String email) {
        Booking booking = findBooking(bookingId);
        if (!booking.getCustomer().getEmail().equals(email)) {
            throw new AccessDeniedException("You can only cancel your own bookings");
        }
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new ConflictException("Only BOOKED bookings can be cancelled");
        }
        if (!LocalDate.now().isBefore(booking.getStartDate())) {
            throw new ConflictException("Cannot cancel on or after the start date");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public List<Booking> findByCustomer(String email) {
        return bookingRepository.findByCustomerEmailOrderByStartDateDesc(email);
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }
}
