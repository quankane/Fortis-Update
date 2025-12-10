package com.example.haus.service;

import com.example.haus.constant.OrderStatus;
import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.product.ReviewRequestDto;
import com.example.haus.domain.dto.response.product.ReviewResponseDto;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.Review;
import com.example.haus.domain.entity.user.User;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.OrderItemRepository;
import com.example.haus.repository.ProductRepository;
import com.example.haus.repository.ReviewRepository;
import com.example.haus.repository.UserRepository;
import com.example.haus.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private User user;
    private Product product;
    private Review review;

    @BeforeEach
    void setup() {
        user = User.builder().id("u1").username("user@mail.com").build();
        product = Product.builder().id(1L).productName("Item").isDeleted(false).build();
        review = Review.builder()
                .id(1L)
                .user(user)
                .product(product)
                .rating(5)
                .content("good")
                .isHidden(false)
                .build();
    }

    @Test
    void createReview_shouldValidatePurchase() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderItemRepository.existsByUserIdAndProductIdAndOrderStatus("u1", 1L, OrderStatus.COMPLETED))
                .thenReturn(true);
        when(reviewRepository.existsByUserIdAndProductId("u1", 1L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto dto = reviewService.createReview("u1", 1L, new ReviewRequestDto(5, "good", null));
        assertThat(dto.getRating()).isEqualTo(5);
    }

    @Test
    void createReview_shouldThrowWhenNotPurchased() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderItemRepository.existsByUserIdAndProductIdAndOrderStatus("u1", 1L, OrderStatus.COMPLETED))
                .thenReturn(false);

        assertThatThrownBy(() -> reviewService.createReview("u1", 1L, new ReviewRequestDto(5, "good", null)))
                .isInstanceOf(InvalidDataException.class);
    }

    @Test
    void getProductReviews_shouldReturnPage() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Page<Review> page = new PageImpl<>(Collections.singletonList(review), PageRequest.of(0, 10), 1);
        when(reviewRepository.findByProductId(org.mockito.Mockito.eq(1L), any()))
                .thenReturn(page);

        PaginationResponseDto<ReviewResponseDto> dto =
                reviewService.getProductReviews(1L, new PaginationRequestDto(0, 10));

        assertThat(dto.getItems()).hasSize(1);
    }

    @Test
    void getProductRatingStatistics_shouldReturnZeroWhenNoReview() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Page<Review> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(reviewRepository.findByProductId(org.mockito.Mockito.eq(1L), any()))
                .thenReturn(page);

        var stats = reviewService.getProductRatingStatistics(1L);
        assertThat(stats.getTotalReviews()).isZero();
    }
}
