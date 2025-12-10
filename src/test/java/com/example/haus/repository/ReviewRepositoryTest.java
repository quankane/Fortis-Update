package com.example.haus.repository;

import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.Review;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ReviewRepositoryTest {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Review persistReview(int rating) {
        User user = User.builder().username("user"+rating).password("pass").role(Role.USER).isDeleted(false).build();
        entityManager.persist(user);
        Product product = Product.builder().productCode("P"+rating).productName("Name").price(10.0).inventoryQuantity(1).isDeleted(false).build();
        entityManager.persist(product);
        Review review = Review.builder()
                .rating(rating)
                .content("cmt")
                .product(product)
                .user(user)
                .isHidden(false)
                .build();
        return reviewRepository.save(review);
    }

    @Test
    void findByProductId_shouldReturnPage() {
        Review review = persistReview(5);
        Page<Review> page = reviewRepository.findByProductId(review.getProduct().getId(), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void findByProductIdAndRating_shouldFilter() {
        Review review = persistReview(4);
        Page<Review> page = reviewRepository.findByProductIdAndRating(review.getProduct().getId(), 4, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
    }
}
