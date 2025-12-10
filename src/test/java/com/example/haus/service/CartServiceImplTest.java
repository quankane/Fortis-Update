package com.example.haus.service;

import com.example.haus.constant.ErrorMessage;
import com.example.haus.domain.dto.request.cart.CartRequest;
import com.example.haus.domain.dto.response.cart.CartItemResponseDto;
import com.example.haus.domain.dto.response.cart.CartResponseDto;
import com.example.haus.domain.dto.response.cart.ProductInCartResponseDto;
import com.example.haus.domain.dto.response.cart.ProductVariationInCartResponseDto;
import com.example.haus.domain.entity.product.Cart;
import com.example.haus.domain.entity.product.CartItem;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.ProductVariation;
import com.example.haus.domain.entity.user.User;
import com.example.haus.domain.mapper.CartItemMapper;
import com.example.haus.domain.mapper.CartMapper;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.repository.*;
import com.example.haus.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartItemMapper cartItemMapper;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductVariationRepository productVariationRepository;
    @Mock
    private CartMapper cartMapper;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Cart cart;
    private ProductVariation variation;
    private Product product;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id("user-1")
                .username("user@mail.com")
                .isDeleted(false)
                .build();

        variation = ProductVariation.builder()
                .id(1L)
                .color("Red")
                .inventoryQuantity(10)
                .soldQuantity(1)
                .price(100.0)
                .build();

        product = Product.builder()
                .id(99L)
                .productName("Chair")
                .productVariations(List.of(variation))
                .build();

        cart = Cart.builder()
                .id(11L)
                .user(user)
                .cartItems(new ArrayList<>())
                .build();
    }

    @Test
    void addToCart_shouldAddNewItem() {
        CartRequest request = new CartRequest(1L, 2);

        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId("user-1")).thenReturn(Optional.of(cart));
        when(productVariationRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(variation));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductVariationInCartResponseDto variationDto = ProductVariationInCartResponseDto.builder()
                .id(1L)
                .cartQuantity(2)
                .isSelected(true)
                .build();
        ProductInCartResponseDto productDto = ProductInCartResponseDto.builder()
                .id(99L)
                .productVariations(new ArrayList<>(List.of(variationDto)))
                .build();

        when(cartItemMapper.groupCartItemByProduct(any())).thenReturn(List.of(productDto));
        when(cartMapper.cartToCartResponse(any(CartItemResponseDto.class)))
                .thenReturn(CartResponseDto.builder().cartItems(new ArrayList<>(List.of(productDto))).build());
        when(productRepository.findByIdWithActiveVariations(99L)).thenReturn(product);

        CartResponseDto response = cartService.addToCart("user@mail.com", request);

        assertThat(response).isNotNull();
        assertThat(response.getCartItems()).hasSize(1);
        assertThat(response.getCartItems().get(0).getProductVariations())
                .anyMatch(v -> v.getCartQuantity() == 2);
    }

    @Test
    void addToCart_shouldRejectInvalidQuantity() {
        CartRequest badRequest = new CartRequest(1L, 0);

        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId("user-1")).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> cartService.addToCart("user@mail.com", badRequest))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining(ErrorMessage.Cart.ERR_CART_QUANTITY_INVALID);
    }

    @Test
    void getCart_shouldReturnMappedCart() {
        CartRequest request = new CartRequest(1L, 1);
        cart.getCartItems().add(CartItem.builder().productVariation(variation).quantity(1).cart(cart).build());

        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUserId("user-1")).thenReturn(Optional.of(cart));

        ProductVariationInCartResponseDto variationDto = ProductVariationInCartResponseDto.builder()
                .id(1L)
                .cartQuantity(1)
                .isSelected(true)
                .build();
        ProductInCartResponseDto productDto = ProductInCartResponseDto.builder()
                .id(99L)
                .productVariations(new ArrayList<>(List.of(variationDto)))
                .build();

        when(cartItemMapper.groupCartItemByProduct(any())).thenReturn(List.of(productDto));
        when(cartMapper.cartToCartResponse(any(CartItemResponseDto.class)))
                .thenReturn(CartResponseDto.builder().cartItems(new ArrayList<>(List.of(productDto))).build());
        when(productRepository.findByIdWithActiveVariations(99L)).thenReturn(product);

        CartResponseDto response = cartService.getCart("user@mail.com");

        assertThat(response.getCartItems()).hasSize(1);
        assertThat(response.getCartItems().get(0).getProductVariations())
                .anyMatch(v -> v.getIsSelected());
    }
}
