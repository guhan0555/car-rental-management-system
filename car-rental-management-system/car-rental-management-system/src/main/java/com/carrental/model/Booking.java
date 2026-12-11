package com.carrental.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Car car;

    @ManyToOne(optional = false)
    private AppUser customer;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualReturnDate;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.BOOKED;

    private BigDecimal totalPrice;
    private BigDecimal penalty = BigDecimal.ZERO;
    private BigDecimal depositAmount;
}
