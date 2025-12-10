package com.example.haus.service;

import com.example.haus.domain.dto.request.category.CategoryRequestDto;
import com.example.haus.domain.dto.response.category.CategoryResponseDto;
import com.example.haus.domain.entity.product.Category;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.mapper.CategoryMapper;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.CategoryRepository;
import com.example.haus.service.impl.CategoryServiceImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CategoryMapper categoryMapper;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private CategoryRequestDto requestDto;
    private Category category;

    @BeforeEach
    void setup() {
        requestDto = new CategoryRequestDto(null, "Chair", "Desc");
        category = Category.builder().id(1L).categoryName("Chair").products(new ArrayList<>()).build();
    }

    @Test
    void addCategory_shouldThrowWhenExists() {
        when(categoryRepository.existsByCategoryName("Chair")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.addCategory(requestDto))
                .isInstanceOf(InvalidDataException.class);
    }

    @Test
    void addCategory_shouldSave() {
        when(categoryRepository.existsByCategoryName("Chair")).thenReturn(false);
        when(categoryMapper.categoryRequestDtoToCategory(requestDto)).thenReturn(category);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        when(categoryMapper.categoryToCategoryResponseDto(any(Category.class)))
                .thenReturn(new CategoryResponseDto());

        CategoryResponseDto result = categoryService.addCategory(requestDto);
        assertThat(result).isNotNull();
        verify(categoryRepository).save(category);
    }

    @Test
    void updateCategory_shouldThrowWhenNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(1L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getCategoryById_shouldReturnDto() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryMapper.categoryToCategoryResponseDto(category))
                .thenReturn(new CategoryResponseDto());

        CategoryResponseDto result = categoryService.getCategoryById(1L);
        assertThat(result).isNotNull();
    }

    @Test
    void getAllSubCategories_shouldMapList() {
        when(categoryRepository.findByParentCategoryIsNotNull()).thenReturn(Collections.emptyList());
        List<CategoryResponseDto> result = categoryService.getAllSubCategories();
        assertThat(result).isEmpty();
    }

    @Test
    void deleteCategory_shouldThrowWhenInUse() {
        Product product = Product.builder().id(1L).productName("P").price(1.0).inventoryQuantity(1).build();
        category.getProducts().add(product);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> categoryService.deleteCategory(1L))
                .isInstanceOf(InvalidDataException.class);
    }
}
