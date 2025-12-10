package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.order.OrderAllRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.response.product.InvoiceResponseDto;
import com.example.haus.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    @WithMockUser(username = "user@mail.com")
    void createOrder_shouldReturnOk() throws Exception {
        OrderAllRequestDto request = new OrderAllRequestDto();
        Mockito.when(orderService.createOrder(Mockito.anyString(), Mockito.any()))
                .thenReturn(1L);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getAllOrders_shouldReturnOk() throws Exception {
        Mockito.when(orderService.getAllOrders(Mockito.any(), Mockito.any()))
                .thenReturn(new PaginationResponseDto<>());

        mockMvc.perform(get("/api/v1" + UrlConstant.Order.GET_ALL_ORDERS)
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void getOrderById_shouldReturnOk() throws Exception {
        Mockito.when(orderService.getOrderById(Mockito.eq(1L), Mockito.anyString()))
                .thenReturn(new Object());

        mockMvc.perform(get("/api/v1" + UrlConstant.Order.GET_ORDER_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateStatus_shouldReturnOk() throws Exception {
        Mockito.when(orderService.updateStatusOrderById(Mockito.eq(1L), Mockito.eq("pending")))
                .thenReturn(new Object());

        mockMvc.perform(patch("/api/v1" + UrlConstant.Order.UPDATE_STATUS_ORDER_BY_ID, 1L)
                        .param("status", "pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void getInvoice_shouldReturnOk() throws Exception {
        Mockito.when(orderService.getInvoiceDetails(Mockito.eq(1L), Mockito.anyString()))
                .thenReturn(new InvoiceResponseDto());

        mockMvc.perform(get("/api/v1/orders/1/invoice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
