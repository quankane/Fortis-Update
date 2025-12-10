package com.example.haus.service;

import com.example.haus.domain.dto.request.promotion.PromotionRequestDto;
import com.example.haus.domain.dto.response.promotion.PromotionResponseDto;
import com.example.haus.domain.entity.product.Category;
import com.example.haus.domain.entity.product.Promotion;
import com.example.haus.domain.mapper.PromotionMapper;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.CategoryRepository;
import com.example.haus.repository.PromotionRepository;
import com.example.haus.service.impl.PromotionServiceImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceImplTest {

    @Mock
    private PromotionRepository promotionRepository;
    @Mock
    private PromotionMapper promotionMapper;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private PromotionServiceImpl promotionService;

    private PromotionRequestDto requestDto;
    private Promotion promotion;

    @BeforeEach
    void setup() {
        requestDto = new PromotionRequestDto(
                "CODE01",
                "desc",
                com.example.haus.constant.promotion.PromotionType.ORDER,
                com.example.haus.constant.promotion.PromotionStatus.ACTIVE,
                java.time.LocalDate.now(),
                java.time.LocalDate.now().plusDays(1),
                1000L,
                5000L,
                10F,
                1L
        );
        promotion = Promotion.builder()
                .id(1L)
                .promotionCode("CODE01")
                .isDeleted(false)
                .build();
    }

    @Test
    void addPromotion_shouldThrowWhenExists() {
        when(promotionRepository.existsByPromotionCodeAndIsDeletedFalse("CODE")).thenReturn(true);
        assertThatThrownBy(() -> promotionService.addPromotion(requestDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void addPromotion_shouldSave() {
        when(promotionRepository.existsByPromotionCodeAndIsDeletedFalse("CODE")).thenReturn(false);
        when(promotionMapper.promotionRequestDtoToPromotion(requestDto)).thenReturn(promotion);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(Category.builder().id(1L).build()));
        when(promotionRepository.save(any(Promotion.class))).thenReturn(promotion);
        when(promotionMapper.promotionToPromotionResponseDto(promotion))
                .thenReturn(new PromotionResponseDto());

        PromotionResponseDto dto = promotionService.addPromotion(requestDto);
        assertThat(dto).isNotNull();
    }

    @Test
    void updatePromotion_shouldThrowWhenNotFound() {
        when(promotionRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> promotionService.updatePromotion(1L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getPromotionByCode_shouldReturnDto() {
        when(promotionRepository.findByPromotionCodeAndIsDeletedFalse("CODE"))
                .thenReturn(Optional.of(promotion));
        when(promotionMapper.promotionToPromotionResponseDto(promotion))
                .thenReturn(new PromotionResponseDto());

        PromotionResponseDto dto = promotionService.getPromotionByPromotionCode("CODE");
        assertThat(dto).isNotNull();
    }
}
