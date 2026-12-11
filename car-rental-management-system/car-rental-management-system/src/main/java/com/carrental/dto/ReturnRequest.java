package com.carrental.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReturnRequest(
        @NotNull LocalDate actualReturnDate,
        @Min(0) int odometerKm) {
}
