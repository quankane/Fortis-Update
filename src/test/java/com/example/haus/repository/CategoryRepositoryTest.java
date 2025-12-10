package com.example.haus.repository;

import com.example.haus.domain.entity.product.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void existsByCategoryName_shouldReturnTrueWhenPresent() {
        Category cat = Category.builder().categoryName("Chair").description("desc").build();
        entityManager.persist(cat);
        entityManager.flush();

        boolean exists = categoryRepository.existsByCategoryName("Chair");
        assertThat(exists).isTrue();
    }

    @Test
    void findByParentCategoryIsNotNull_shouldReturnChildCategories() {
        Category parent = Category.builder().categoryName("Parent").description("desc").build();
        entityManager.persist(parent);
        Category child = Category.builder().categoryName("Child").description("desc").parentCategory(parent).build();
        entityManager.persist(child);
        entityManager.flush();

        List<Category> children = categoryRepository.findByParentCategoryIsNotNull();
        assertThat(children).hasSize(1);
        assertThat(children.get(0).getParentCategory()).isNotNull();
    }
}
