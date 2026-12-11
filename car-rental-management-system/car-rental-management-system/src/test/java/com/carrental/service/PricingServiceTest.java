package com.carrental.service;

import com.carrental.model.Car;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricing = new PricingService();

    private Car car() {
        Car c = new Car();
        c.setPricePerDay(new BigDecimal("2000"));
        return c;
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    @Test
    void threeWeekdaysHaveNoSurcharge() {
        // Mon 1 Mar 2027 to Wed 3 Mar 2027
        assertMoney("6000.00", pricing.calculateRent(car(),
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 3)));
    }

    @Test
    void weekendDaysCostTwentyPercentMore() {
        // Sat 6 Mar and Sun 7 Mar 2027: 2 x 2400
        assertMoney("4800.00", pricing.calculateRent(car(),
                LocalDate.of(2027, 3, 6), LocalDate.of(2027, 3, 7)));
    }

    @Test
    void sevenDayRentalGetsTenPercentDiscount() {
        // Mon to Sun: 5 x 2000 + 2 x 2400 = 14800, minus 10% = 13320
        assertMoney("13320.00", pricing.calculateRent(car(),
                LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 7)));
    }

    @Test
    void peakSeasonAddsThirtyPercent() {
        // Wed 16 Dec 2026 is a weekday inside the peak window: 2000 x 1.3
        assertMoney("2600.00", pricing.calculateRent(car(),
                LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 16)));
    }

    @Test
    void lateReturnIsChargedPerExtraDay() {
        assertMoney("6000.00", pricing.calculatePenalty(car(),
                LocalDate.of(2027, 3, 14), LocalDate.of(2027, 3, 16)));
    }

    @Test
    void onTimeReturnHasNoPenalty() {
        assertMoney("0", pricing.calculatePenalty(car(),
                LocalDate.of(2027, 3, 14), LocalDate.of(2027, 3, 14)));
    }

    @Test
    void depositIsTwoDaysRent() {
        assertMoney("4000.00", pricing.calculateDeposit(car()));
    }
}
