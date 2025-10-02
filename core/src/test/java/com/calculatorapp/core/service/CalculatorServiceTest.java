package com.calculatorapp.core.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorServiceTest {

    private final CalculatorService calculator = new CalculatorService();

    @Test
    void testAddition() {
        assertEquals(new BigDecimal("5"), calculator.add(new BigDecimal("2"), new BigDecimal("3")));
        assertEquals(new BigDecimal("-1"), calculator.add(new BigDecimal("-3"), new BigDecimal("2")));
        assertEquals(new BigDecimal("1E21"),
                calculator.add(new BigDecimal("999999999999999999999"),
                        new BigDecimal("1")));
        assertEquals(new BigDecimal("3.3333"), calculator.add(new BigDecimal("1.1111"), new BigDecimal("2.2222")));
    }

    @Test
    void testSubtraction() {
        assertEquals(new BigDecimal("-1"), calculator.subtract(new BigDecimal("2"), new BigDecimal("3")));
        assertEquals(new BigDecimal("-5"), calculator.subtract(new BigDecimal("-3"), new BigDecimal("2")));
        assertEquals(new BigDecimal("999999999999999999998"),
                calculator.subtract(new BigDecimal("999999999999999999999"),
                        new BigDecimal("1")));
        assertEquals(new BigDecimal("-1.1111"), calculator.subtract(new BigDecimal("1.1111"), new BigDecimal("2.2222")));
    }

    @Test
    void testMultiplication() {
        assertEquals(new BigDecimal("6"), calculator.multiply(new BigDecimal("2"), new BigDecimal("3")));
        assertEquals(new BigDecimal("-6"), calculator.multiply(new BigDecimal("-2"), new BigDecimal("3")));
        assertEquals(new BigDecimal("0"), calculator.multiply(new BigDecimal("0"), new BigDecimal("12345")));
        assertEquals(new BigDecimal("2.4691356"), calculator.multiply(new BigDecimal("1.2345678"), new BigDecimal("2")));
    }

    @Test
    void testDivision() {
        assertEquals(new BigDecimal("2.5"), calculator.divide(new BigDecimal("5"), new BigDecimal("2")));
        assertEquals(new BigDecimal("3.333"), calculator.divide(new BigDecimal("10"), new BigDecimal("3")).setScale(3, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("2"), calculator.divide(new BigDecimal("4"), new BigDecimal("2")));
        assertEquals(new BigDecimal("-2"), calculator.divide(new BigDecimal("-4"), new BigDecimal("2")));
        assertThrows(ArithmeticException.class, () -> calculator.divide(new BigDecimal("1"), BigDecimal.ZERO));
    }

    @Test
    void testHighPrecision() {
        BigDecimal a = new BigDecimal("123456789.123456789123456789");
        BigDecimal b = new BigDecimal("0.000000001");
        BigDecimal result = calculator.multiply(a, b);
        assertEquals(new BigDecimal("0.123456789123456789123456789"), result.stripTrailingZeros());
    }
}

