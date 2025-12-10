package com.example.haus.service;

import com.example.haus.domain.dto.request.product.AddFavoriteRequestDto;
import com.example.haus.domain.dto.response.product.FavoriteResponseDto;
import com.example.haus.domain.entity.product.Favorite;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.FavoriteRepository;
import com.example.haus.repository.ProductRepository;
import com.example.haus.repository.UserRepository;
import com.example.haus.service.impl.FavoriteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    @Mock
    private FavoriteRepository favoriteRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private User user;
    private Product product;
    private Favorite favorite;

    @BeforeEach
    void setup() {
        user = User.builder()
                .id("u1")
                .username("user@mail.com")
                .password("Pass@123")
                .role(Role.USER)
                .isDeleted(false)
                .build();
        product = Product.builder()
                .id(1L)
                .productCode("P1")
                .productName("Name")
                .price(10.0)
                .isDeleted(false)
                .build();
        favorite = Favorite.of(user, product);
        favorite.setId(10L);
    }

    @Test
    void addFavorite_shouldReturnExistingIfPresent() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(favoriteRepository.findByUserIdAndProductId("u1", 1L))
                .thenReturn(Optional.of(favorite));

        FavoriteResponseDto response = favoriteService.addFavorite("u1", new AddFavoriteRequestDto(1L));
        assertThat(response.getId()).isEqualTo(10L);
    }

    @Test
    void addFavorite_shouldThrowWhenProductMissing() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> favoriteService.addFavorite("u1", new AddFavoriteRequestDto(1L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getFavorites_shouldReturnPage() {
        Page<FavoriteResponseDto> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(favoriteRepository.findByUserIdWithProductDetails(any(), any())).thenReturn(page);

        var result = favoriteService.getFavorites("u1", new com.example.haus.domain.dto.pagination.PaginationRequestDto(1, 10));
        assertThat(result.getItems()).isEmpty();
    }

    @Test
    void checkFavorite_shouldReturnFlag() {
        when(favoriteRepository.findByUserIdAndProductId("u1", 1L)).thenReturn(Optional.of(favorite));
        var result = favoriteService.checkFavorite("u1", 1L);
        assertThat(result.getIsFavorited()).isTrue();
    }
}
