package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.category.CategoryRequestDto;
import com.example.haus.domain.dto.response.category.CategoryResponseDto;
import com.example.haus.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    private CategoryRequestDto sample() {
        return new CategoryRequestDto(null, "Sofa", "Desc");
    }

    @Test
    void addCategory_shouldReturnOk() throws Exception {
        Mockito.when(categoryService.addCategory(Mockito.any()))
                .thenReturn(new CategoryResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Category.ADD_CATEGORY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getCategoryById_shouldReturnOk() throws Exception {
        Mockito.when(categoryService.getCategoryById(1L)).thenReturn(new CategoryResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Category.GET_CATEGORY_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getAllSubCategories_shouldReturnOk() throws Exception {
        Mockito.when(categoryService.getAllSubCategories()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1" + UrlConstant.Category.GET_ALL_SUB_CATEGORY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateCategory_shouldReturnOk() throws Exception {
        Mockito.when(categoryService.updateCategory(Mockito.eq(1L), Mockito.any()))
                .thenReturn(new CategoryResponseDto());

        mockMvc.perform(put("/api/v1" + UrlConstant.Category.UPDATE_CATEGORY, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deleteCategory_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Category.DELETE_CATEGORY, 1L))
                .andExpect(status().isOk());
    }

    @Test
    void searchCategory_shouldReturnOk() throws Exception {
        PaginationResponseDto<CategoryResponseDto> response = new PaginationResponseDto<>();
        Mockito.when(categoryService.searchCategoryByKeywordAndSortByKeyword(Mockito.any(), Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1" + UrlConstant.Category.SEARCH_CATEGORY_BY_NAME_AND_SORT_BY_KEYWORD)
                        .param("keyword", "sofa")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
