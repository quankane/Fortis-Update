package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.request.product.CreateProductVariationRequestDto;
import com.example.haus.domain.dto.request.product.UpdateProductVariationRequestDto;
import com.example.haus.domain.dto.response.product.ProductVariationResponseDto;
import com.example.haus.service.ProductVariationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductVariationController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductVariationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductVariationService productVariationService;

    @Test
    void getVariationsByProduct_shouldReturnOk() throws Exception {
        Mockito.when(productVariationService.getProductVariationsByProductId(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_PRODUCT_VARIATIONS_BY_PRODUCT_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getVariationById_shouldReturnOk() throws Exception {
        Mockito.when(productVariationService.getProductVariationById(1L))
                .thenReturn(new ProductVariationResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_PRODUCT_VARIATION_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void createVariation_shouldReturnCreated() throws Exception {
        CreateProductVariationRequestDto requestDto = new CreateProductVariationRequestDto(1L, "red", "M", 10.0, 5);
        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(requestDto)
        );
        MockMultipartFile image = new MockMultipartFile("imageFile", "img.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes());
        Mockito.when(productVariationService.createProductVariation(Mockito.any(), Mockito.any()))
                .thenReturn(new ProductVariationResponseDto());

        mockMvc.perform(multipart("/api/v1" + UrlConstant.Product.CREATE_PRODUCT_VARIATION)
                        .file(requestPart)
                        .file(image))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateVariation_shouldReturnOk() throws Exception {
        UpdateProductVariationRequestDto requestDto = new UpdateProductVariationRequestDto(1L, "red", "M", 10.0, 5);
        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(requestDto)
        );
        Mockito.when(productVariationService.updateProductVariation(Mockito.eq(1L), Mockito.any(), Mockito.any()))
                .thenReturn(new ProductVariationResponseDto());

        mockMvc.perform(multipart("/api/v1" + UrlConstant.Product.UPDATE_PRODUCT_VARIATION)
                        .file(requestPart)
                        .with(request -> {
                            request.setParameter("productVariantId", "1");
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deleteVariation_shouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Product.DELETE_PRODUCT_VARIATION, 1L))
                .andExpect(status().isOk());
    }
}
