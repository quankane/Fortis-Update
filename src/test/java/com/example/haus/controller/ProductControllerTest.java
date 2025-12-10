package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.product.ProductRequestDto;
import com.example.haus.domain.dto.request.product.UpdateProductRequestDto;
import com.example.haus.domain.dto.response.product.ProductResponseDto;
import com.example.haus.service.ProductService;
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

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    void getProductById_shouldReturnOk() throws Exception {
        Mockito.when(productService.getProductById(1L)).thenReturn(new ProductResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_PRODUCT_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void createProduct_shouldReturnCreated() throws Exception {
        ProductRequestDto requestDto = new ProductRequestDto(
                "Sofa",
                100.0,
                "desc",
                "detail",
                java.util.List.of("Cat"),
                "wood"
        );
        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(requestDto)
        );
        MockMultipartFile image = new MockMultipartFile("images", "img.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes());

        Mockito.when(productService.createProduct(Mockito.any(), Mockito.any())).thenReturn(new ProductResponseDto());

        mockMvc.perform(multipart("/api/v1" + UrlConstant.Product.CREATE_PRODUCT)
                        .file(requestPart)
                        .file(image))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateProduct_shouldReturnOk() throws Exception {
        UpdateProductRequestDto requestDto = new UpdateProductRequestDto(
                "Sofa",
                120.0,
                "desc",
                "detail",
                5,
                java.util.List.of("Cat"),
                "wood",
                java.util.List.of(1L, 2L)
        );
        MockMultipartFile requestPart = new MockMultipartFile(
                "request",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(requestDto)
        );
        MockMultipartFile image = new MockMultipartFile("images", "img.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes());

        Mockito.when(productService.updateProduct(Mockito.eq(1L), Mockito.any(), Mockito.any()))
                .thenReturn(new ProductResponseDto());

        mockMvc.perform(multipart("/api/v1" + UrlConstant.Product.UPDATE_PRODUCT, 1L)
                        .file(requestPart)
                        .file(image)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deleteProduct_shouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Product.DELETE_PRODUCT, 1L))
                .andExpect(status().isOk());
    }

    @Test
    void getProductsByCategory_shouldReturnOk() throws Exception {
        PaginationResponseDto<ProductResponseDto> response = new PaginationResponseDto<>();
        Mockito.when(productService.getProductsByCategoryId(Mockito.eq(1L), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_PRODUCTS_BY_CATEGORY_ID, 1L)
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("sortBy", "asc")
                        .param("search", "keyword:a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void filterProducts_shouldReturnOk() throws Exception {
        PaginationResponseDto<ProductResponseDto> response = new PaginationResponseDto<>();
        Mockito.when(productService.filterProducts(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.FILTER_PRODUCTS)
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("sortBy", "asc")
                        .param("search", "keyword:a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getAllProducts_shouldReturnOk() throws Exception {
        PaginationResponseDto<ProductResponseDto> response = new PaginationResponseDto<>();
        Mockito.when(productService.getAllProducts(Mockito.any())).thenReturn(response);

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_ALL_PRODUCTS)
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("sortBy", "productName")
                        .param("sortType", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
