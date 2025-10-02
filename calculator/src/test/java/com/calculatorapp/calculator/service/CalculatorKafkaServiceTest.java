package com.calculatorapp.calculator.service;

import com.calculatorapp.calculator.dto.CalcRequest;
import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.core.service.CalculatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CalculatorKafkaServiceTest {

    private CalculatorService calculatorService;
    private KafkaTemplate<String, CalcResponse> kafkaTemplate;
    private CalculatorKafkaService kafkaService;

    @BeforeEach
    void setup() {
        calculatorService = mock(CalculatorService.class);
        kafkaTemplate = mock(KafkaTemplate.class);
        kafkaService = new CalculatorKafkaService(calculatorService, kafkaTemplate);
    }
    @Test
    void testAddition() {
        CalcRequest request = new CalcRequest("add", new BigDecimal("2"), new BigDecimal("3"));
        when(calculatorService.add(new BigDecimal("2"), new BigDecimal("3"))).thenReturn(new BigDecimal("5"));

        kafkaService.processRequest(request);

        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("5"), response.getResult());
        assertEquals("add", response.getOperation());
    }

    @Test
    void testSubtraction() {
        CalcRequest request = new CalcRequest("subtract", new BigDecimal("5"), new BigDecimal("3"));
        when(calculatorService.subtract(new BigDecimal("5"), new BigDecimal("3"))).thenReturn(new BigDecimal("2"));

        kafkaService.processRequest(request);

        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("2"), response.getResult());
        assertEquals("subtract", response.getOperation());
    }

    @Test
    void testMultiplication() {
        CalcRequest request = new CalcRequest("multiply", new BigDecimal("4"), new BigDecimal("3"));
        when(calculatorService.multiply(new BigDecimal("4"), new BigDecimal("3"))).thenReturn(new BigDecimal("12"));

        kafkaService.processRequest(request);

        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("12"), response.getResult());
        assertEquals("multiply", response.getOperation());
    }

    @Test
    void testDivision() {
        CalcRequest request = new CalcRequest("divide", new BigDecimal("10"), new BigDecimal("2"));
        when(calculatorService.divide(new BigDecimal("10"), new BigDecimal("2"))).thenReturn(new BigDecimal("5"));

        kafkaService.processRequest(request);

        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("5"), response.getResult());
        assertEquals("divide", response.getOperation());
    }

    @Test
    void testDivisionByZero() {
        CalcRequest request = new CalcRequest("divide", new BigDecimal("1"), BigDecimal.ZERO);
        when(calculatorService.divide(BigDecimal.ONE, BigDecimal.ZERO)).thenThrow(new ArithmeticException("Division by zero"));

        kafkaService.processRequest(request);

        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.ERROR, response.getStatus());
        assertNull(response.getResult());
        assertEquals("divide", response.getOperation());
    }


    @Test
    void testHandleCalcRequest_success() {
        CalcRequest request = new CalcRequest("add", new BigDecimal("2"), new BigDecimal("3"));


        when(calculatorService.add(new BigDecimal("2"), new BigDecimal("3")))
                .thenReturn(new BigDecimal("5"));

        kafkaService.processRequest(request);


        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate, times(1)).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("5"), response.getResult());
        assertEquals("add", response.getOperation());
    }

    @Test
    void testHandleCalcRequest_error() {
        CalcRequest request = new CalcRequest("divide", new BigDecimal("1"), BigDecimal.ZERO);


        when(calculatorService.divide(BigDecimal.ONE, BigDecimal.ZERO))
                .thenThrow(new ArithmeticException("Division by zero"));

        kafkaService.processRequest(request);


        ArgumentCaptor<CalcResponse> captor = ArgumentCaptor.forClass(CalcResponse.class);
        verify(kafkaTemplate, times(1)).send(eq("calc-responses"), captor.capture());

        CalcResponse response = captor.getValue();
        assertEquals(Status.ERROR, response.getStatus());
        assertNull(response.getResult());
        assertEquals("divide", response.getOperation());
    }
}
