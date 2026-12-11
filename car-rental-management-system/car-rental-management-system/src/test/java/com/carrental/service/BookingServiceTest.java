package com.carrental.service;

import com.carrental.dto.BookingRequest;
import com.carrental.exception.ConflictException;
import com.carrental.model.AppUser;
import com.carrental.model.Car;
import com.carrental.model.CarStatus;
import com.carrental.repository.BookingRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    BookingRepository bookingRepository;
    @Mock
    CarRepository carRepository;
    @Mock
    UserRepository userRepository;
    @Spy
    PricingService pricingService = new PricingService();
    @InjectMocks
    BookingService bookingService;

    @Test
    void overlappingBookingIsRejected() {
        Car car = new Car();
        car.setId(7L);
        car.setStatus(CarStatus.AVAILABLE);
        car.setPricePerDay(new BigDecimal("2000"));

        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(new AppUser()));
        when(carRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(car));
        when(bookingRepository.countOverlaps(eq(7L), any(), any())).thenReturn(1L);

        BookingRequest req = new BookingRequest(7L,
                LocalDate.of(2027, 3, 12), LocalDate.of(2027, 3, 16));

        assertThrows(ConflictException.class, () -> bookingService.createBooking(req, "a@b.com"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void endBeforeStartIsRejected() {
        BookingRequest req = new BookingRequest(7L,
                LocalDate.of(2027, 3, 16), LocalDate.of(2027, 3, 12));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(req, "a@b.com"));
    }
}
