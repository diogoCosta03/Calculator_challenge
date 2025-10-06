package com.calculatorapp.calculator.listener;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.service.CalculatorKafkaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class KafkaRequestListener {

    private static final Logger logger = LoggerFactory.getLogger(KafkaRequestListener.class);
    private final CalculatorKafkaService calculatorService;

    public KafkaRequestListener(CalculatorKafkaService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @KafkaListener(topics = "${kafka.topic.requests}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload CalcRequest request,
                       @Header(KafkaHeaders.RECEIVED_KEY) String requestId) {
        logger.info("Received calculation request: requestId={}, operation={}, a={}, b={}",
                requestId, request.getOperation(), request.getA(), request.getB());

        try {
            calculatorService.processRequest(requestId, request);
        } catch (Exception e) {
            logger.error("Error processing request: requestId={}, error={}", requestId, e.getMessage(), e);
        }
    }
}