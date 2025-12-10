package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.service.MomoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MomoController.class)
@AutoConfigureMockMvc(addFilters = false)
class MomoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MomoService momoService;

    @Test
    void createOrder_shouldReturnOk() throws Exception {
        Mockito.when(momoService.createPaymentOrder(1L))
                .thenReturn(Map.of("resultCode", "0"));

        mockMvc.perform(post("/api/v1" + UrlConstant.Payment.MOMO_CREATE_ORDER)
                        .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void ipn_shouldReturnOk() throws Exception {
        Mockito.when(momoService.handleIpnCallback(Mockito.any())).thenReturn(true);

        mockMvc.perform(post("/api/v1" + UrlConstant.Payment.MOMO_IPN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());
    }

    @Test
    void callback_shouldReturnOk() throws Exception {
        Mockito.when(momoService.handleRedirectCallback(Mockito.any()))
                .thenReturn(Map.of("status", "success"));

        mockMvc.perform(get("/api/v1" + UrlConstant.Payment.MOMO_CALLBACK))
                .andExpect(status().isOk());
    }
}
