package com.carrental.dto;

import com.carrental.model.Booking;
import com.carrental.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        String carName,
        String registrationNumber,
        String customerName,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate actualReturnDate,
        BookingStatus status,
        BigDecimal totalPrice,
        BigDecimal penalty,
        BigDecimal depositAmount) {

    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getCar().getBrand() + " " + b.getCar().getModel(),
                b.getCar().getRegistrationNumber(),
                b.getCustomer().getName(),
                b.getStartDate(),
                b.getEndDate(),
                b.getActualReturnDate(),
                b.getStatus(),
                b.getTotalPrice(),
                b.getPenalty(),
                b.getDepositAmount());
    }
}
