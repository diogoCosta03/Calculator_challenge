package com.calculatorapp.calculator.service;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.core.service.CalculatorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CalculatorKafkaService {

    private static final Logger logger = LoggerFactory.getLogger(CalculatorKafkaService.class);
    private final CalculatorService calculator;
    private final KafkaTemplate<String, CalcResponse> kafkaTemplate;

    @Value("${kafka.topic.responses}")
    private String responseTopic;

    public CalculatorKafkaService(CalculatorService calculator, KafkaTemplate<String, CalcResponse> kafkaTemplate) {
        this.calculator = calculator;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void processRequest(String requestId, CalcRequest request) {
        BigDecimal result;
        Status status;
        String errorMessage = null;

        try {
            switch (request.getOperation()) {
                case "add" -> result = calculator.add(request.getA(), request.getB());
                case "subtract" -> result = calculator.subtract(request.getA(), request.getB());
                case "multiply" -> result = calculator.multiply(request.getA(), request.getB());
                case "divide" -> result = calculator.divide(request.getA(), request.getB());
                default -> throw new IllegalArgumentException("Invalid operation: " + request.getOperation());
            }
            status = Status.SUCCESS;
            logger.info("Calculation successful: requestId={}, operation={}, result={}",
                    requestId, request.getOperation(), result);
        } catch (Exception e) {
            result = null;
            status = Status.ERROR;
            errorMessage = e.getMessage();
            logger.error("Calculation failed: requestId={}, operation={}, error={}",
                    requestId, request.getOperation(), e.getMessage());
        }

        CalcResponse response = new CalcResponse(result, status, request.getOperation());

        Message<CalcResponse> message = MessageBuilder
                .withPayload(response)
                .setHeader(KafkaHeaders.KEY, requestId)
                .setHeader(KafkaHeaders.TOPIC, responseTopic)
                .build();

        kafkaTemplate.send(message);
        logger.info("Sent response: requestId={}, status={}", requestId, status);
    }
}