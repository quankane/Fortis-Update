package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.promotion.PromotionRequestDto;
import com.example.haus.domain.dto.response.promotion.PromotionResponseDto;
import com.example.haus.service.PromotionService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PromotionController.class)
@AutoConfigureMockMvc(addFilters = false)
class PromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PromotionService promotionService;

    private PromotionRequestDto sample() {
        return new PromotionRequestDto(
                "PROMO01",
                "Desc",
                com.example.haus.constant.promotion.PromotionType.ORDER,
                com.example.haus.constant.promotion.PromotionStatus.ACTIVE,
                java.time.LocalDate.now(),
                java.time.LocalDate.now().plusDays(1),
                1000L,
                5000L,
                10F,
                1L
        );
    }

    @Test
    void addPromotion_shouldReturnOk() throws Exception {
        Mockito.when(promotionService.addPromotion(Mockito.any()))
                .thenReturn(new PromotionResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Promotion.ADD_PROMOTION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getPromotionById_shouldReturnOk() throws Exception {
        Mockito.when(promotionService.getPromotionById(1L))
                .thenReturn(new PromotionResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Promotion.GET_PROMOTION_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updatePromotion_shouldReturnOk() throws Exception {
        Mockito.when(promotionService.updatePromotion(Mockito.eq(1L), Mockito.any()))
                .thenReturn(new PromotionResponseDto());

        mockMvc.perform(put("/api/v1" + UrlConstant.Promotion.UPDATE_PROMOTION, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deletePromotion_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Promotion.DELETE_PROMOTION, 1L))
                .andExpect(status().isOk());
    }

    @Test
    void getPromotionByCode_shouldReturnOk() throws Exception {
        Mockito.when(promotionService.getPromotionByPromotionCode("CODE"))
                .thenReturn(new PromotionResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Promotion.GET_PROMOTION_BY_CODE, "CODE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void filterPromotion_shouldReturnOk() throws Exception {
        Mockito.when(promotionService.filterPromotions(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(new PaginationResponseDto<>());

        mockMvc.perform(get("/api/v1" + UrlConstant.Promotion.FILTER_PROMOTION)
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("sortByPrice", "asc")
                        .param("search", "type:active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
