package com.carrental.controller;

import com.carrental.dto.BookingRequest;
import com.carrental.dto.BookingResponse;
import com.carrental.dto.ReturnRequest;
import com.carrental.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody BookingRequest req, Authentication auth) {
        return BookingResponse.from(bookingService.createBooking(req, auth.getName()));
    }

    @GetMapping("/my")
    public List<BookingResponse> mine(Authentication auth) {
        return bookingService.findByCustomer(auth.getName()).stream()
                .map(BookingResponse::from)
                .toList();
    }

    /** ADMIN or STAFF only (enforced in SecurityConfig). */
    @PutMapping("/{id}/return")
    public BookingResponse returnCar(@PathVariable Long id, @Valid @RequestBody ReturnRequest req) {
        return BookingResponse.from(bookingService.returnCar(id, req));
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        return BookingResponse.from(bookingService.cancel(id, auth.getName()));
    }
}
