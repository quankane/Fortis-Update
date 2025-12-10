package com.example.haus.service;

import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.request.product.ProductRequestDto;
import com.example.haus.domain.dto.response.product.ProductResponseDto;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.mapper.ProductMapper;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.CategoryRepository;
import com.example.haus.repository.MediaRepository;
import com.example.haus.repository.ProductRepository;
import com.example.haus.service.impl.ProductServiceImpl;
import com.example.haus.util.UploadFileUtil;
import jakarta.persistence.EntityManager;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UploadFileUtil uploadFileUtil;
    @Mock
    private MediaRepository mediaRepository;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;

    @BeforeEach
    void setup() {
        product = Product.builder()
                .id(1L)
                .productCode("P001")
                .productName("Sofa")
                .price(10.0)
                .inventoryQuantity(5)
                .soldQuantity(0)
                .build();
    }

    @Test
    void getProductById_shouldReturnDto() {
        when(productRepository.findByIdWithActiveVariations(1L)).thenReturn(product);
        when(productMapper.productToProductResponse(product)).thenReturn(new ProductResponseDto());

        ProductResponseDto result = productService.getProductById(1L);
        assertThat(result).isNotNull();
    }

    @Test
    void getProductById_shouldThrowWhenMissing() {
        when(productRepository.findByIdWithActiveVariations(1L)).thenReturn(null);

        assertThatThrownBy(() -> productService.getProductById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getAllProducts_shouldReturnPage() {
        PaginationRequestDto paginationRequest = new PaginationRequestDto(0, 10, "productName", "ASC");
        Page<Product> page = new PageImpl<>(Collections.singletonList(product), PageRequest.of(0, 10), 1);
        when(productRepository.findAllActiveProducts(any())).thenReturn(page);
        when(productMapper.productToProductResponse(product)).thenReturn(new ProductResponseDto());

        PaginationResponseDto<ProductResponseDto> response = productService.getAllProducts(paginationRequest);
        assertThat(response.getItems()).hasSize(1);
    }
}
