package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.product.ReviewRequestDto;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import com.example.haus.security.CustomUserDetails;
import com.example.haus.service.ReviewService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReviewService reviewService;

    private TestingAuthenticationToken auth;

    @BeforeEach
    void setup() {
        User user = User.builder()
                .id("u1")
                .username("user@mail.com")
                .password("Pass@123")
                .role(Role.USER)
                .build();
        auth = new TestingAuthenticationToken(new CustomUserDetails(user), null);
    }

    private ReviewRequestDto sample() {
        return new ReviewRequestDto(5, "Good", null);
    }

    @Test
    void createReview_shouldReturnCreated() throws Exception {
        Mockito.when(reviewService.createReview(Mockito.eq("u1"), Mockito.eq(1L), Mockito.any()))
                .thenReturn(new Object());

        mockMvc.perform(post("/api/v1" + UrlConstant.Review.CREATE_REVIEW, 1L)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateReview_shouldReturnOk() throws Exception {
        Mockito.when(reviewService.updateReview(Mockito.eq("u1"), Mockito.eq(1L), Mockito.any()))
                .thenReturn(new Object());

        mockMvc.perform(put("/api/v1" + UrlConstant.Review.UPDATE_REVIEW, 1L)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sample())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deleteReview_shouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Review.DELETE_REVIEW, 1L)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(auth)))
                .andExpect(status().isOk());
    }

    @Test
    void getReviewById_shouldReturnOk() throws Exception {
        Mockito.when(reviewService.getReviewById(1L)).thenReturn(new Object());

        mockMvc.perform(get("/api/v1" + UrlConstant.Review.GET_REVIEW_BY_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getProductReviews_shouldReturnOk() throws Exception {
        Mockito.when(reviewService.getProductReviews(Mockito.eq(1L), Mockito.any()))
                .thenReturn(new PaginationResponseDto<>());

        mockMvc.perform(get("/api/v1" + UrlConstant.Review.GET_PRODUCT_REVIEWS, 1L)
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk());
    }
}
