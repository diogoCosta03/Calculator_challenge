package com.calculatorapp.rest.listener;


import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.rest.service.CalculatorRestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class KafkaResponseListener {

    private static final Logger logger = LoggerFactory.getLogger(KafkaResponseListener.class);
    private final CalculatorRestService calculatorRestService;

    public KafkaResponseListener(CalculatorRestService calculatorRestService) {
        this.calculatorRestService = calculatorRestService;
    }

    @KafkaListener(topics = "${kafka.topic.responses}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(@Payload CalcResponse response,
                       @Header(KafkaHeaders.RECEIVED_KEY) String requestId) {
        logger.info("Received response for request: id={}, result={}, status={}",
                requestId, response.getResult(), response.getStatus());

        calculatorRestService.completeRequest(requestId, response);
    }
}