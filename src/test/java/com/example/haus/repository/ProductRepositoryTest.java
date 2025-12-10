package com.example.haus.repository;

import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.ProductVariation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Product persistProduct(String code, boolean deleted) {
        Product product = Product.builder()
                .productCode(code)
                .productName("Name " + code)
                .price(10.0)
                .inventoryQuantity(5)
                .soldQuantity(0)
                .isDeleted(deleted)
                .build();
        entityManager.persist(product);
        entityManager.flush();
        return product;
    }

    @Test
    void existsByProductNameAndIsDeletedFalse_shouldRespectDeletedFlag() {
        persistProduct("P1", false);
        persistProduct("P2", true);

        assertThat(productRepository.existsByProductNameAndIsDeletedFalse("Name P1")).isTrue();
        assertThat(productRepository.existsByProductNameAndIsDeletedFalse("Name P2")).isFalse();
    }

    @Test
    void existsByProductCode_shouldReturnTrue() {
        persistProduct("CODE-1", false);
        assertThat(productRepository.existsByProductCode("CODE-1")).isTrue();
    }

    @Test
    void findAllActiveProducts_shouldExcludeDeleted() {
        persistProduct("A1", false);
        persistProduct("A2", true);

        Page<Product> page = productRepository.findAllActiveProducts(PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void findByIdWithActiveVariations_shouldReturnProduct() {
        Product product = persistProduct("X1", false);
        ProductVariation variation = ProductVariation.builder()
                .color("Red")
                .size("M")
                .price(10.0)
                .inventoryQuantity(2)
                .soldQuantity(0)
                .isDeleted(false)
                .product(product)
                .build();
        entityManager.persist(variation);
        entityManager.flush();

        Product found = productRepository.findByIdWithActiveVariations(product.getId());
        assertThat(found).isNotNull();
        assertThat(found.getProductVariations()).isNotEmpty();
    }
}
