package com.example.haus.repository;

import com.example.haus.domain.entity.product.Promotion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PromotionRepositoryTest {

    @Autowired
    private PromotionRepository promotionRepository;

    @Test
    void updateExpiredPromotions_shouldUpdateStatus() {
        Promotion promotion = Promotion.builder()
                .promotionCode("CODE")
                .status(com.example.haus.constant.promotion.PromotionStatus.ACTIVE)
                .endDate(LocalDate.now().minusDays(1))
                .isDeleted(false)
                .build();
        promotionRepository.save(promotion);

        int updated = promotionRepository.updateExpiredPromotions(LocalDate.now());
        assertThat(updated).isEqualTo(1);
    }
}
