package com.calculatorapp.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorServiceTest {

    private CalculatorService calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalculatorService();
    }

    @Test
    void testAddPositiveNumbers() {
        BigDecimal result = calculator.add(new BigDecimal("10"), new BigDecimal("5"));
        assertEquals(new BigDecimal("15"), result);
    }

    @Test
    void testAddNegativeNumbers() {
        BigDecimal result = calculator.add(new BigDecimal("-10"), new BigDecimal("-5"));
        assertEquals(new BigDecimal("-15"), result);
    }

    @Test
    void testAddWithDecimals() {
        BigDecimal result = calculator.add(new BigDecimal("10.5"), new BigDecimal("5.5"));
        assertEquals(new BigDecimal("16"), result);
    }

    @Test
    void testSubtractPositiveNumbers() {
        BigDecimal result = calculator.subtract(new BigDecimal("10"), new BigDecimal("5"));
        assertEquals(new BigDecimal("5"), result);
    }

    @Test
    void testSubtractResultNegative() {
        BigDecimal result = calculator.subtract(new BigDecimal("5"), new BigDecimal("10"));
        assertEquals(new BigDecimal("-5"), result);
    }

    @Test
    void testMultiplyPositiveNumbers() {
        BigDecimal result = calculator.multiply(new BigDecimal("10"), new BigDecimal("5"));
        assertTrue(result.compareTo(new BigDecimal("50")) == 0);
    }

    @Test
    void testMultiplyWithDecimals() {
        BigDecimal result = calculator.multiply(new BigDecimal("2.5"), new BigDecimal("4"));
        assertTrue(result.compareTo(new BigDecimal("10")) == 0);
    }

    @Test
    void testMultiplyByZero() {
        BigDecimal result = calculator.multiply(new BigDecimal("100"), BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void testDividePositiveNumbers() {
        BigDecimal result = calculator.divide(new BigDecimal("10"), new BigDecimal("2"));
        assertEquals(new BigDecimal("5"), result);
    }

    @Test
    void testDivideWithDecimals() {
        BigDecimal result = calculator.divide(new BigDecimal("10"), new BigDecimal("4"));
        assertTrue(result.compareTo(new BigDecimal("2.5")) == 0);
    }

    @Test
    void testDivideByZeroThrowsException() {
        assertThrows(ArithmeticException.class, () -> {
            calculator.divide(new BigDecimal("10"), BigDecimal.ZERO);
        });
    }

    @Test
    void testArbitraryPrecisionLargeNumbers() {
        BigDecimal a = new BigDecimal("999999999999999999999999999999.123456789");
        BigDecimal b = new BigDecimal("111111111111111111111111111111.987654321");
        BigDecimal result = calculator.add(a, b);
        assertNotNull(result);
        assertTrue(result.precision() > 30);
    }

    @Test
    void testStripTrailingZeros() {
        BigDecimal result = calculator.add(new BigDecimal("1.10"), new BigDecimal("2.20"));
        assertEquals("3.3", result.toString());
    }
}