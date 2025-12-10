package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.request.cart.CartRequest;
import com.example.haus.domain.dto.request.cart.UpdateCartRequest;
import com.example.haus.domain.dto.response.cart.CartResponseDto;
import com.example.haus.domain.dto.response.cart.ProductInCartResponseDto;
import com.example.haus.domain.dto.response.cart.ProductVariationInCartResponseDto;
import com.example.haus.domain.dto.response.product.MediaResponseDto;
import com.example.haus.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CartController.class)
@AutoConfigureMockMvc(addFilters = false)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CartService cartService;

    private CartResponseDto cartResponse;

    @BeforeEach
    void setup() {
        ProductVariationInCartResponseDto variation = ProductVariationInCartResponseDto.builder()
                .id(1L)
                .color("Red")
                .size("M")
                .price(100.0)
                .inventoryQuantity(10)
                .soldQuantity(2)
                .cartQuantity(1)
                .discountPercent(0F)
                .media(new MediaResponseDto(1L, "http://image", null))
                .isSelected(true)
                .build();

        ProductInCartResponseDto product = ProductInCartResponseDto.builder()
                .id(99L)
                .productName("Chair")
                .productVariations(List.of(variation))
                .build();

        cartResponse = CartResponseDto.builder()
                .cartItems(List.of(product))
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void addItemToCart_shouldReturnOk() throws Exception {
        Mockito.when(cartService.addToCart(eq("user@mail.com"), any(CartRequest.class)))
                .thenReturn(cartResponse);

        CartRequest request = new CartRequest(1L, 2);

        mockMvc.perform(post("/api/v1" + UrlConstant.Cart.ADD_CART)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void getCart_shouldReturnOk() throws Exception {
        Mockito.when(cartService.getCart("user@mail.com")).thenReturn(cartResponse);

        mockMvc.perform(get("/api/v1" + UrlConstant.Cart.GET_CART_BY_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void removeItem_shouldReturnOk() throws Exception {
        Mockito.when(cartService.removeItem("user@mail.com", 1L)).thenReturn(cartResponse);

        mockMvc.perform(delete("/api/v1" + UrlConstant.Cart.REMOVE_CART_ITEM_FROM_CART, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void updateCart_shouldReturnOk() throws Exception {
        Mockito.when(cartService.updateCart(eq("user@mail.com"), any(UpdateCartRequest.class)))
                .thenReturn(cartResponse);

        UpdateCartRequest request = new UpdateCartRequest(2L, 3, 1L);

        mockMvc.perform(patch("/api/v1" + UrlConstant.Cart.UPDATE_CART)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    @WithMockUser(username = "user@mail.com")
    void clearCart_shouldReturnOk() throws Exception {
        Mockito.doNothing().when(cartService).clearCart("user@mail.com");

        mockMvc.perform(delete("/api/v1" + UrlConstant.Cart.DELETE_CART))
                .andExpect(status().isOk());
    }
}
