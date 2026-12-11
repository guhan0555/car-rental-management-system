package com.carrental.service;

import com.carrental.model.Car;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class PricingService {

    private static final BigDecimal WEEKEND_MULTIPLIER = new BigDecimal("1.20");
    private static final BigDecimal PEAK_MULTIPLIER = new BigDecimal("1.30");
    private static final BigDecimal LATE_MULTIPLIER = new BigDecimal("1.5");

    /** Number of rental days, counting both the start and the end date. */
    public long countDays(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public BigDecimal calculateRent(Car car, LocalDate start, LocalDate end) {
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            BigDecimal rate = car.getPricePerDay();
            if (isWeekend(d)) {
                rate = rate.multiply(WEEKEND_MULTIPLIER);
            }
            if (isPeakSeason(d)) {
                rate = rate.multiply(PEAK_MULTIPLIER);
            }
            total = total.add(rate);
        }
        long days = countDays(start, end);
        BigDecimal discount = days >= 30 ? new BigDecimal("0.20")
                : days >= 7 ? new BigDecimal("0.10")
                : BigDecimal.ZERO;
        total = total.multiply(BigDecimal.ONE.subtract(discount));
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateDeposit(Car car) {
        return car.getPricePerDay().multiply(BigDecimal.valueOf(2))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculatePenalty(Car car, LocalDate dueDate, LocalDate returnedOn) {
        if (!returnedOn.isAfter(dueDate)) {
            return BigDecimal.ZERO.setScale(2);
        }
        long lateDays = ChronoUnit.DAYS.between(dueDate, returnedOn);
        return car.getPricePerDay().multiply(LATE_MULTIPLIER)
                .multiply(BigDecimal.valueOf(lateDays))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isWeekend(LocalDate d) {
        DayOfWeek w = d.getDayOfWeek();
        return w == DayOfWeek.SATURDAY || w == DayOfWeek.SUNDAY;
    }

    /** Peak season: 15 December to 5 January. */
    private boolean isPeakSeason(LocalDate d) {
        return (d.getMonthValue() == 12 && d.getDayOfMonth() >= 15)
                || (d.getMonthValue() == 1 && d.getDayOfMonth() <= 5);
    }
}
