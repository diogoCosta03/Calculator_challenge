package com.calculatorapp.rest.controller;

import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.rest.service.CalculatorRestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    private static final Logger logger = LoggerFactory.getLogger(CalculatorController.class);
    private final CalculatorRestService calculatorService;

    public CalculatorController(CalculatorRestService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping("/sum")
    public ResponseEntity<CalcResponse> sum(
            @RequestParam("a") BigDecimal a,
            @RequestParam("b") BigDecimal b) {
        return performCalculation("add", a, b);
    }

    @GetMapping("/subtract")
    public ResponseEntity<CalcResponse> subtract(
            @RequestParam("a") BigDecimal a,
            @RequestParam("b") BigDecimal b) {
        return performCalculation("subtract", a, b);
    }

    @GetMapping("/multiply")
    public ResponseEntity<CalcResponse> multiply(
            @RequestParam("a") BigDecimal a,
            @RequestParam("b") BigDecimal b) {
        return performCalculation("multiply", a, b);
    }

    @GetMapping("/divide")
    public ResponseEntity<CalcResponse> divide(
            @RequestParam("a") BigDecimal a,
            @RequestParam("b") BigDecimal b) {
        return performCalculation("divide", a, b);
    }

    private ResponseEntity<CalcResponse> performCalculation(String operation, BigDecimal a, BigDecimal b) {
        logger.info("Received REST request: operation={}, a={}, b={}", operation, a, b);

        if (a == null || b == null) {
            CalcResponse errorResponse = new CalcResponse(null, Status.ERROR, operation);
            logger.error("Invalid request: missing operands");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            CalcResponse response = calculatorService.calculate(operation, a, b);

            if (response.getStatus() == Status.SUCCESS) {
                logger.info("Returning successful response: operation={}, result={}", operation, response.getResult());
                return ResponseEntity.ok(response);
            } else {
                logger.error("Calculation failed: operation={}", operation);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            logger.error("Error processing calculation: operation={}, error={}", operation, e.getMessage(), e);
            CalcResponse errorResponse = new CalcResponse(null, Status.ERROR, operation);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}