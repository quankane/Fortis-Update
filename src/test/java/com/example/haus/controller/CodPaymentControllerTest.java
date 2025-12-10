package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.request.product.CodPaymentRequestDto;
import com.example.haus.domain.dto.response.product.CodPaymentResponseDto;
import com.example.haus.service.CodPaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CodPaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class CodPaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CodPaymentService codPaymentService;

    @Test
    void processCodPayment_shouldReturnOk() throws Exception {
        CodPaymentRequestDto request = new CodPaymentRequestDto(1L, "0123", "note");
        Mockito.when(codPaymentService.processCodPayment(Mockito.any()))
                .thenReturn(new CodPaymentResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Payment.COD_PAYMENT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
