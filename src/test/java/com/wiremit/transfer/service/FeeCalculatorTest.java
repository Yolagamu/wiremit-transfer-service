package com.wiremit.transfer.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    private final FeeCalculator feeCalculator = new FeeCalculator();

    @Test
    void shouldCalculateMinimumFeeForTenDollars() {
        assertEquals(
                new BigDecimal("2.00"),
                feeCalculator.calculateFee(new BigDecimal("10.00")));
    }

    @Test
    void shouldCalculateMinimumFeeForFiftyDollars() {
        assertEquals(
                new BigDecimal("2.00"),
                feeCalculator.calculateFee(new BigDecimal("50.00")));
    }

    @Test
    void shouldCalculateMinimumFeeForSixtySixDollarsAndSixtySevenCents() {
        assertEquals(
                new BigDecimal("2.00"),
                feeCalculator.calculateFee(new BigDecimal("66.67")));
    }

    @Test
    void shouldCalculateThreePercentForOneHundredDollars() {
        assertEquals(
                new BigDecimal("3.00"),
                feeCalculator.calculateFee(new BigDecimal("100.00")));
    }

    @Test
    void shouldCalculateThirtyDollarsForOneThousandDollars() {
        assertEquals(
                new BigDecimal("30.00"),
                feeCalculator.calculateFee(new BigDecimal("1000.00")));
    }

    @Test
    void shouldRejectAmountBelowMinimum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(new BigDecimal("5.00")));
    }

    @Test
    void shouldRejectAmountAboveMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(new BigDecimal("1500.00")));
    }
}