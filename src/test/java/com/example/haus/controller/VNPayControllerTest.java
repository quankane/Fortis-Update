package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.service.VNPayService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = VNPayController.class)
@AutoConfigureMockMvc(addFilters = false)
class VNPayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VNPayService vnPayService;

    @MockBean
    private HttpServletRequest httpServletRequest;

    @Test
    void getVnpayUrl_shouldReturnOk() throws Exception {
        Mockito.when(vnPayService.createVNPayUrl(Mockito.eq(1L), Mockito.any()))
                .thenReturn("http://pay");

        mockMvc.perform(get("/api/v1" + UrlConstant.Payment.GET_PAYMENT_URL)
                        .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void ipn_shouldReturnOk() throws Exception {
        Mockito.when(vnPayService.processVNPayIPN(Mockito.any()))
                .thenReturn(Map.of("status", "ok"));

        mockMvc.perform(get("/api/v1" + UrlConstant.Payment.VNPAY_IPN))
                .andExpect(status().isOk());
    }

    @Test
    void returnCallback_shouldReturnOk() throws Exception {
        Mockito.when(vnPayService.handleVNPayReturn(Mockito.any()))
                .thenReturn(Map.of("success", true));

        mockMvc.perform(get("/api/v1" + UrlConstant.Payment.VNPAY_RETURN))
                .andExpect(status().isOk());
    }
}
