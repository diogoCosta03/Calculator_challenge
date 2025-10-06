package com.calculatorapp.rest.service;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.dto.CalcResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class CalculatorRestService {

    private static final Logger logger = LoggerFactory.getLogger(CalculatorRestService.class);

    private final KafkaTemplate<String, CalcRequest> kafkaTemplate;
    private final Map<String, CompletableFuture<CalcResponse>> pendingRequests = new ConcurrentHashMap<>();

    @Value("${kafka.topic.requests}")
    private String requestTopic;

    @Value("${calculator.response.timeout}")
    private long timeout;

    public CalculatorRestService(KafkaTemplate<String, CalcRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CalcResponse calculate(String operation, BigDecimal a, BigDecimal b) throws Exception {
        String requestId = UUID.randomUUID().toString();
        CalcRequest request = new CalcRequest(operation, a, b);

        logger.info("Sending calculation request: id={}, operation={}, a={}, b={}",
                requestId, operation, a, b);

        CompletableFuture<CalcResponse> future = new CompletableFuture<>();
        pendingRequests.put(requestId, future);

        try {
            kafkaTemplate.send(requestTopic, requestId, request);

            CalcResponse response = future.get(timeout, TimeUnit.MILLISECONDS);
            logger.info("Received calculation response: id={}, result={}, status={}",
                    requestId, response.getResult(), response.getStatus());

            return response;
        } catch (TimeoutException e) {
            logger.error("Request timeout: id={}", requestId);
            throw new RuntimeException("Calculation request timed out");
        } finally {
            pendingRequests.remove(requestId);
        }
    }

    public void completeRequest(String requestId, CalcResponse response) {
        CompletableFuture<CalcResponse> future = pendingRequests.get(requestId);
        if (future != null) {
            future.complete(response);
        }
    }
}