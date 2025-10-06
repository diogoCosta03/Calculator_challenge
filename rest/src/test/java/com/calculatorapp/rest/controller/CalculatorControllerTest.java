package com.calculatorapp.rest.controller;

import com.calculatorapp.calculator.dto.CalcResponse;
import com.calculatorapp.calculator.dto.Status;
import com.calculatorapp.rest.service.CalculatorRestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalculatorController.class)
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CalculatorRestService calculatorRestService;

    @Test
    void testSumEndpoint() throws Exception {
        CalcResponse response = new CalcResponse(new BigDecimal("15"), Status.SUCCESS, "add");
        when(calculatorRestService.calculate(eq("add"), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/calculator/sum")
                        .param("a", "10")
                        .param("b", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(15))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.operation").value("add"));
    }

    @Test
    void testSubtractEndpoint() throws Exception {
        CalcResponse response = new CalcResponse(new BigDecimal("5"), Status.SUCCESS, "subtract");
        when(calculatorRestService.calculate(eq("subtract"), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/calculator/subtract")
                        .param("a", "10")
                        .param("b", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(5))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void testMultiplyEndpoint() throws Exception {
        CalcResponse response = new CalcResponse(new BigDecimal("50"), Status.SUCCESS, "multiply");
        when(calculatorRestService.calculate(eq("multiply"), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/calculator/multiply")
                        .param("a", "10")
                        .param("b", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(50))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void testDivideEndpoint() throws Exception {
        CalcResponse response = new CalcResponse(new BigDecimal("2"), Status.SUCCESS, "divide");
        when(calculatorRestService.calculate(eq("divide"), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/calculator/divide")
                        .param("a", "10")
                        .param("b", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(2))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void testSumWithDecimals() throws Exception {
        CalcResponse response = new CalcResponse(new BigDecimal("15.75"), Status.SUCCESS, "add");
        when(calculatorRestService.calculate(eq("add"), any(), any())).thenReturn(response);

        mockMvc.perform(get("/api/calculator/sum")
                        .param("a", "10.25")
                        .param("b", "5.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(15.75));
    }

    @Test
    void testMissingParameterA() throws Exception {
        mockMvc.perform(get("/api/calculator/sum")
                        .param("b", "5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testMissingParameterB() throws Exception {
        mockMvc.perform(get("/api/calculator/sum")
                        .param("a", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDivisionError() throws Exception {
        when(calculatorRestService.calculate(eq("divide"), any(), any()))
                .thenThrow(new RuntimeException("Division by zero"));

        mockMvc.perform(get("/api/calculator/divide")
                        .param("a", "10")
                        .param("b", "0"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }

    @Test
    void testServiceTimeout() throws Exception {
        when(calculatorRestService.calculate(eq("multiply"), any(), any()))
                .thenThrow(new RuntimeException("Calculation request timed out"));

        mockMvc.perform(get("/api/calculator/multiply")
                        .param("a", "5")
                        .param("b", "5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value("ERROR"));
    }
}