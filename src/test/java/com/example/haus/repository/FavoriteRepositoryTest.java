package com.example.haus.repository;

import com.example.haus.domain.entity.product.Favorite;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class FavoriteRepositoryTest {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User persistUser() {
        User user = User.builder()
                .id(null)
                .username("user@mail.com")
                .password("Pass@123")
                .email("user@mail.com")
                .role(Role.USER)
                .isDeleted(false)
                .build();
        return userRepository.save(user);
    }

    private Product persistProduct() {
        Product product = Product.builder()
                .productCode("CODE")
                .productName("Name")
                .price(10.0)
                .inventoryQuantity(5)
                .isDeleted(false)
                .build();
        return productRepository.save(product);
    }

    private Favorite persistFavorite(User user, Product product) {
        Favorite favorite = Favorite.of(user, product);
        return favoriteRepository.save(favorite);
    }

    @Test
    void findByUserIdAndProductId_shouldReturnFavorite() {
        User user = persistUser();
        Product product = persistProduct();
        Favorite favorite = persistFavorite(user, product);

        Optional<Favorite> found = favoriteRepository.findByUserIdAndProductId(user.getId(), product.getId());
        assertThat(found).isPresent();
    }

    @Test
    void findByUserIdWithProductDetails_shouldReturnPage() {
        User user = persistUser();
        Product product = persistProduct();
        persistFavorite(user, product);

        Page<com.example.haus.domain.dto.response.product.FavoriteResponseDto> page =
                favoriteRepository.findByUserIdWithProductDetails(user.getId(), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void deleteByUserIdAndProductId_shouldRemoveRecord() {
        User user = persistUser();
        Product product = persistProduct();
        persistFavorite(user, product);

        int deleted = favoriteRepository.deleteByUserIdAndProductId(user.getId(), product.getId());
        assertThat(deleted).isEqualTo(1);
    }
}
