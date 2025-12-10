package com.example.haus.repository;

import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.ProductVariation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductVariationRepositoryTest {

    @Autowired
    private ProductVariationRepository productVariationRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    private ProductVariation persistVariation(boolean deleted) {
        Product product = Product.builder()
                .productCode("CODE")
                .productName("Name")
                .price(10.0)
                .inventoryQuantity(5)
                .isDeleted(false)
                .build();
        productRepository.save(product);
        ProductVariation variation = ProductVariation.builder()
                .color("red")
                .size("M")
                .price(10.0)
                .inventoryQuantity(2)
                .product(product)
                .isDeleted(deleted)
                .build();
        return productVariationRepository.save(variation);
    }

    @Test
    void findByProductIdAndIsDeletedFalse_shouldReturnActive() {
        ProductVariation variation = persistVariation(false);
        List<ProductVariation> list = productVariationRepository.findByProductIdAndIsDeletedFalse(variation.getProduct().getId());
        assertThat(list).hasSize(1);
    }

    @Test
    void findByIdAndIsDeletedFalse_shouldFilterDeleted() {
        ProductVariation active = persistVariation(false);
        ProductVariation deleted = persistVariation(true);

        Optional<ProductVariation> foundActive = productVariationRepository.findByIdAndIsDeletedFalse(active.getId());
        Optional<ProductVariation> foundDeleted = productVariationRepository.findByIdAndIsDeletedFalse(deleted.getId());

        assertThat(foundActive).isPresent();
        assertThat(foundDeleted).isEmpty();
    }
}
