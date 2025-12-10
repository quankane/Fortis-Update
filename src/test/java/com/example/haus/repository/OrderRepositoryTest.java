package com.example.haus.repository;

import com.example.haus.constant.OrderStatus;
import com.example.haus.domain.entity.product.Order;
import com.example.haus.domain.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Order persistOrder(String orderNumber, OrderStatus status, LocalDate date) {
        User user = User.builder().username(orderNumber + "@mail.com").password("pass").role(com.example.haus.domain.entity.user.Role.USER).isDeleted(false).build();
        entityManager.persist(user);
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .status(status)
                .totalAmount(100.0)
                .orderDate(date)
                .user(user)
                .build();
        return orderRepository.save(order);
    }

    @Test
    void findByStatus_shouldReturnPage() {
        persistOrder("ORD-1", OrderStatus.PENDING, LocalDate.now());
        Page<Order> page = orderRepository.findByStatus(OrderStatus.PENDING, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void findByQuarter_shouldReturnList() {
        persistOrder("ORD-2", OrderStatus.COMPLETED, LocalDate.now());
        var list = orderRepository.findByQuarter( (LocalDate.now().getMonthValue()-1)/3 +1 , LocalDate.now().getYear());
        assertThat(list).isNotEmpty();
    }
}
