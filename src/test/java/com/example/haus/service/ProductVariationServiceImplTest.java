package com.example.haus.service;

import com.example.haus.constant.CommonConstant;
import com.example.haus.domain.dto.request.product.CreateProductVariationRequestDto;
import com.example.haus.domain.dto.request.product.UpdateProductVariationRequestDto;
import com.example.haus.domain.dto.response.product.ProductVariationResponseDto;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.ProductVariation;
import com.example.haus.domain.mapper.ProductVariationMapper;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.ProductRepository;
import com.example.haus.repository.ProductVariationRepository;
import com.example.haus.service.impl.ProductVariationServiceImpl;
import com.example.haus.util.UpdateSoldQuantityUtil;
import com.example.haus.util.UploadFileUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductVariationServiceImplTest {

    @Mock
    private ProductVariationRepository productVariationRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UploadFileUtil uploadFileUtil;
    @Mock
    private UpdateSoldQuantityUtil updateSoldQuantityUtil;
    @Mock
    private ProductVariationMapper productVariationMapper;

    @InjectMocks
    private ProductVariationServiceImpl productVariationService;

    private Product product;
    private ProductVariation variation;

    @BeforeEach
    void setup() {
        product = Product.builder()
                .id(1L)
                .inventoryQuantity(5)
                .isDeleted(false)
                .build();
        variation = ProductVariation.builder()
                .id(2L)
                .product(product)
                .inventoryQuantity(2)
                .isDeleted(false)
                .build();
    }

    @Test
    void getProductVariationById_shouldThrowWhenDeleted() {
        variation.setIsDeleted(true);
        when(productVariationRepository.findById(2L)).thenReturn(Optional.of(variation));

        assertThatThrownBy(() -> productVariationService.getProductVariationById(2L))
                .isInstanceOf(InvalidDataException.class);
    }

    @Test
    void createProductVariation_shouldSave() {
        CreateProductVariationRequestDto request = new CreateProductVariationRequestDto(1L, "red", "M", 10.0, 5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productVariationMapper.toProductVariation(request)).thenReturn(variation);
        when(uploadFileUtil.uploadFile(any(MultipartFile.class))).thenReturn("url");
        when(productVariationRepository.save(any(ProductVariation.class))).thenReturn(variation);
        when(productVariationMapper.toProductVariationResponseDto(variation)).thenReturn(new ProductVariationResponseDto());

        var dto = productVariationService.createProductVariation(request, null);
        assertThat(dto).isNotNull();
    }

    @Test
    void getProductVariationsByProduct_shouldReturnList() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productVariationRepository.findByProductIdAndIsDeletedFalse(1L))
                .thenReturn(Collections.singletonList(variation));
        when(productVariationMapper.toListProductVariationResponseDto(any())).thenReturn(Collections.emptyList());

        var list = productVariationService.getProductVariationsByProductId(1L);
        assertThat(list).isNotNull();
    }
}
