package com.example.haus.service;

import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.response.statistic.RecentOrderResponseDto;
import com.example.haus.domain.entity.product.Order;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.mapper.OrderMapper;
import com.example.haus.domain.mapper.ProductMapper;
import com.example.haus.repository.OrderRepository;
import com.example.haus.repository.ProductRepository;
import com.example.haus.service.impl.StatisticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private StatisticsServiceImpl statisticsService;

    @Test
    void getOrderByMonth_shouldReturnMap() {
        Order order = Order.builder()
                .id(1L)
                .totalAmount(100.0)
                .status(com.example.haus.constant.OrderStatus.COMPLETED)
                .orderDate(LocalDate.now())
                .build();

        when(orderRepository.findByQuarter(org.mockito.Mockito.anyInt(), org.mockito.Mockito.anyInt()))
                .thenReturn(Collections.singletonList(order));
        when(orderRepository.findAll()).thenReturn(Collections.singletonList(order));

        Map<String, Object> result = statisticsService.getOrderByMonth();
        assertThat(result).isNotEmpty();
        assertThat(result.get("totalOrders")).isNotNull();
    }

    @Test
    void getRecentOrders_shouldReturnPage() {
        Page<Order> page = new PageImpl<>(Collections.singletonList(new Order()), PageRequest.of(0, 10), 1);
        when(orderRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 10)))
                .thenReturn(page);
        when(orderMapper.orderToRecentOrderResponseDto(org.mockito.Mockito.any()))
                .thenReturn(new RecentOrderResponseDto());

        PaginationResponseDto<RecentOrderResponseDto> dto =
                statisticsService.getRecentOrders(new PaginationRequestDto(0, 10));
        assertThat(dto.getItems()).hasSize(1);
    }

    @Test
    void getBestSellers_shouldReturnPage() {
        Page<Product> page = new PageImpl<>(Collections.singletonList(Product.builder().id(1L).build()), PageRequest.of(0, 10), 1);
        when(productRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 10)))
                .thenReturn(page);
        when(productMapper.toProductStatisticResponseDto(org.mockito.Mockito.any()))
                .thenReturn(new com.example.haus.domain.dto.response.product.ProductStatisticResponseDto());

        var dto = statisticsService.getBestSellers(new PaginationRequestDto(0, 10));
        assertThat(dto.getItems()).hasSize(1);
    }
}
