package com.calculatorapp.calculator.dto;

import java.math.BigDecimal;

public class CalcResponse {

    private BigDecimal result;
    private Status status;
    private String operation;

    public CalcResponse() {
    }

    public CalcResponse(BigDecimal result, Status status, String operation) {
        this.result = result;
        this.status = status;
        this.operation = operation;
    }

    public BigDecimal getResult() {
        return result;
    }

    public void setResult(BigDecimal result) {
        this.result = result;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }
}
