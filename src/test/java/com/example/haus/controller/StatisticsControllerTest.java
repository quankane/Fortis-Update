package com.example.haus.controller;

import com.example.haus.service.StatisticsService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = StatisticsController.class)
@AutoConfigureMockMvc(addFilters = false)
class StatisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatisticsService statisticsService;

    @Test
    void getOrderByMonth_shouldReturnOk() throws Exception {
        Mockito.when(statisticsService.getOrderByMonth()).thenReturn(new Object());

        mockMvc.perform(get("/api/v1/statistics/order-by-month"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getRecentOrders_shouldReturnOk() throws Exception {
        Mockito.when(statisticsService.getRecentOrders(Mockito.any()))
                .thenReturn(new Object());

        mockMvc.perform(get("/api/v1/statistics/get-recent-order")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void getBestSellers_shouldReturnOk() throws Exception {
        Mockito.when(statisticsService.getBestSellers(Mockito.any()))
                .thenReturn(new Object());

        mockMvc.perform(get("/api/v1/statistics/get-best-seller")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk());
    }
}
