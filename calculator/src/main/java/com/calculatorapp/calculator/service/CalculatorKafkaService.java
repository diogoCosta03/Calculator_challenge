package com.calculatorapp.calculator.service;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.core.service.CalculatorService;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CalculatorKafkaService {

    private final CalculatorService calculator;  // Core service
    private final KafkaTemplate<String, CalcResponse> kafkaTemplate;

    public CalculatorKafkaService(CalculatorService calculator, KafkaTemplate<String, CalcResponse> kafkaTemplate) {
        this.calculator = calculator;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void processRequest(CalcRequest request) {
        BigDecimal result;
        Status status;
        try {
            switch (request.getOperation()) {
                case "add" -> result = calculator.add(request.getA(), request.getB());
                case "subtract" -> result = calculator.subtract(request.getA(), request.getB());
                case "multiply" -> result = calculator.multiply(request.getA(), request.getB());
                case "divide" -> result = calculator.divide(request.getA(), request.getB());
                default -> throw new IllegalArgumentException("Invalid operation");
            }
            status = Status.SUCCESS;
        } catch (Exception e) {
            result = null;
            status = Status.ERROR;
        }

        CalcResponse response = new CalcResponse(result, status, request.getOperation());
        kafkaTemplate.send("calc-responses", response);
    }
}
