package com.carrental.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long carId,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull LocalDate endDate) {
}
