package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.product.AddFavoriteRequestDto;
import com.example.haus.domain.dto.response.product.CheckFavoriteResponseDto;
import com.example.haus.domain.dto.response.product.FavoriteResponseDto;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import com.example.haus.security.CustomUserDetails;
import com.example.haus.service.FavoriteService;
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

import java.util.Collections;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FavoriteController.class)
@AutoConfigureMockMvc(addFilters = false)
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FavoriteService favoriteService;

    private TestingAuthenticationToken authToken;

    @BeforeEach
    void setup() {
        User user = User.builder()
                .id("u1")
                .username("user@mail.com")
                .password("Pass@123")
                .role(Role.USER)
                .build();
        CustomUserDetails cud = new CustomUserDetails(user);
        authToken = new TestingAuthenticationToken(cud, null);
    }

    @Test
    void addFavorite_shouldReturnCreated() throws Exception {
        AddFavoriteRequestDto request = new AddFavoriteRequestDto(1L);
        Mockito.when(favoriteService.addFavorite(Mockito.eq("u1"), Mockito.any()))
                .thenReturn(FavoriteResponseDto.builder().id(10L).build());

        mockMvc.perform(post("/api/v1" + UrlConstant.Product.ADD_FAVORITE)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(authToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void removeFavorite_shouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Product.REMOVE_FAVORITE, 1L)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(authToken)))
                .andExpect(status().isOk());
    }

    @Test
    void getFavorites_shouldReturnOk() throws Exception {
        Mockito.when(favoriteService.getFavorites(Mockito.eq("u1"), Mockito.any()))
                .thenReturn(new PaginationResponseDto<>());

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.GET_FAVORITES)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(authToken))
                        .param("pageNum", "1")
                        .param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void checkFavorite_shouldReturnOk() throws Exception {
        Mockito.when(favoriteService.checkFavorite("u1", 1L))
                .thenReturn(CheckFavoriteResponseDto.builder().isFavorited(true).build());

        mockMvc.perform(get("/api/v1" + UrlConstant.Product.CHECK_FAVORITE, 1L)
                        .with(SecurityMockMvcRequestPostProcessors.authentication(authToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }
}
