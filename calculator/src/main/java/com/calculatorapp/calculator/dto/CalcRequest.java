package com.calculatorapp.calculator.dto;

import java.math.BigDecimal;

public class CalcRequest {
    private String operation;
    private BigDecimal a;
    private BigDecimal b;

    public CalcRequest() {
    }

    public CalcRequest(String operation, BigDecimal a, BigDecimal b) {
        this.operation = operation;
        this.a = a;
        this.b = b;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public BigDecimal getA() {
        return a;
    }

    public void setA(BigDecimal a) {
        this.a = a;
    }

    public BigDecimal getB() {
        return b;
    }

    public void setB(BigDecimal b) {
        this.b = b;
    }

    @Override
    public String toString() {
        return "CalcRequest{" +
                "operation='" + operation + '\'' +
                ", a=" + a +
                ", b=" + b +
                '}';
    }
}
