package com.calculatorapp.core.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;



@Service
public class CalculatorService {

    public BigDecimal add(BigDecimal a, BigDecimal b) {
        return a.add(b).stripTrailingZeros();
    }

    public BigDecimal subtract(BigDecimal a, BigDecimal b) {
        return a.subtract(b).stripTrailingZeros();
    }

    public BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return a.multiply(b).stripTrailingZeros();
    }

    public BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Division by zero");
        }

        BigDecimal result = a.divide(b, MathContext.DECIMAL128);
        return result.stripTrailingZeros();
    }

}
