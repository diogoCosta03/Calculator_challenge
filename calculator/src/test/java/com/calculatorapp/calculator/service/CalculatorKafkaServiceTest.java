package com.calculatorapp.calculator.service;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.core.service.CalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculatorKafkaServiceTest {

    @Mock
    private CalculatorService calculatorService;

    @Mock
    private KafkaTemplate<String, CalcResponse> kafkaTemplate;

    private CalculatorKafkaService calculatorKafkaService;

    @BeforeEach
    void setUp() {
        calculatorKafkaService = new CalculatorKafkaService(calculatorService, kafkaTemplate);
        ReflectionTestUtils.setField(calculatorKafkaService, "responseTopic", "calc-responses");
    }

    @Test
    void testProcessAddRequest() {
        CalcRequest request = new CalcRequest("add", new BigDecimal("10"), new BigDecimal("5"));
        when(calculatorService.add(any(), any())).thenReturn(new BigDecimal("15"));

        calculatorKafkaService.processRequest("test-id", request);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(kafkaTemplate).send(messageCaptor.capture());

        Message<CalcResponse> message = messageCaptor.getValue();
        CalcResponse response = message.getPayload();

        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("15"), response.getResult());
        assertEquals("add", response.getOperation());
    }

    @Test
    void testProcessSubtractRequest() {
        CalcRequest request = new CalcRequest("subtract", new BigDecimal("20"), new BigDecimal("5"));
        when(calculatorService.subtract(any(), any())).thenReturn(new BigDecimal("15"));

        calculatorKafkaService.processRequest("test-id-2", request);

        verify(kafkaTemplate, times(1)).send(any(Message.class));
    }

    @Test
    void testProcessMultiplyRequest() {
        CalcRequest request = new CalcRequest("multiply", new BigDecimal("4"), new BigDecimal("5"));
        when(calculatorService.multiply(any(), any())).thenReturn(new BigDecimal("20"));

        calculatorKafkaService.processRequest("test-id-3", request);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(kafkaTemplate).send(messageCaptor.capture());

        CalcResponse response = (CalcResponse) messageCaptor.getValue().getPayload();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("20"), response.getResult());
    }

    @Test
    void testProcessDivideByZero() {
        CalcRequest request = new CalcRequest("divide", new BigDecimal("10"), BigDecimal.ZERO);
        when(calculatorService.divide(any(), any())).thenThrow(new ArithmeticException("Division by zero"));

        calculatorKafkaService.processRequest("test-id-4", request);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(kafkaTemplate).send(messageCaptor.capture());

        CalcResponse response = (CalcResponse) messageCaptor.getValue().getPayload();
        assertEquals(Status.ERROR, response.getStatus());
        assertNull(response.getResult());
    }

    @Test
    void testProcessInvalidOperation() {
        CalcRequest request = new CalcRequest("invalid", new BigDecimal("10"), new BigDecimal("5"));

        calculatorKafkaService.processRequest("test-id-5", request);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(kafkaTemplate).send(messageCaptor.capture());

        CalcResponse response = (CalcResponse) messageCaptor.getValue().getPayload();
        assertEquals(Status.ERROR, response.getStatus());
        assertNull(response.getResult());
    }

    @Test
    void testRequestIdPreservedInResponse() {
        CalcRequest request = new CalcRequest("add", new BigDecimal("1"), new BigDecimal("1"));
        when(calculatorService.add(any(), any())).thenReturn(new BigDecimal("2"));

        String requestId = "unique-request-id-123";
        calculatorKafkaService.processRequest(requestId, request);

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(kafkaTemplate).send(messageCaptor.capture());

        Message message = messageCaptor.getValue();
        assertEquals(requestId, message.getHeaders().get("kafka_messageKey"));
    }
}