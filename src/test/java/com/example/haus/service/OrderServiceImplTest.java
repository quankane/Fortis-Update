package com.example.haus.service;

import com.example.haus.constant.OrderStatus;
import com.example.haus.domain.dto.pagination.PaginationRequestDto;
import com.example.haus.domain.dto.pagination.PaginationResponseDto;
import com.example.haus.domain.dto.response.product.OrderResponseDto;
import com.example.haus.domain.entity.address.Address;
import com.example.haus.domain.entity.product.Order;
import com.example.haus.domain.entity.product.OrderItem;
import com.example.haus.domain.entity.product.Product;
import com.example.haus.domain.entity.product.ProductVariation;
import com.example.haus.domain.entity.product.payment.Payment;
import com.example.haus.domain.entity.product.payment.PaymentStatus;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import com.example.haus.domain.mapper.*;
import com.example.haus.exception.InvalidDataException;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.*;
import com.example.haus.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private AddressRepository addressRepository;
    @Mock
    private OrderItemMapper orderItemMapper;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductVariationRepository productVariationRepository;
    @Mock
    private PromotionRepository promotionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private PaymentMapper paymentMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PromotionMapper promotionMapper;
    @Mock
    private MediaMapper mediaMapper;
    @Mock
    private AddressMapper addressMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User user;
    private Order order;

    @BeforeEach
    void setup() {
        user = User.builder()
                .id("u1")
                .username("user@mail.com")
                .password("Pass@123")
                .role(Role.USER)
                .isDeleted(false)
                .build();

        Payment payment = Payment.builder()
                .id("p1")
                .amount(100.0)
                .status(PaymentStatus.PENDING)
                .build();

        Address address = Address.builder()
                .id(1L)
                .isDeleted(false)
                .build();

        Product product = Product.builder()
                .id(10L)
                .productName("Item")
                .price(50.0)
                .inventoryQuantity(2)
                .isDeleted(false)
                .build();

        ProductVariation variation = ProductVariation.builder()
                .id(20L)
                .product(product)
                .price(50.0)
                .inventoryQuantity(2)
                .isDeleted(false)
                .build();

        OrderItem item = OrderItem.builder()
                .id(30L)
                .quantity(2)
                .priceAtSale(50.0)
                .productVariation(variation)
                .build();

        order = Order.builder()
                .id(1L)
                .orderNumber("ORD-1")
                .status(OrderStatus.PENDING)
                .totalAmount(100.0)
                .shippingFee(0.0)
                .orderDate(LocalDate.now())
                .user(user)
                .payment(payment)
                .shippingAddress(address)
                .orderItems(List.of(item))
                .build();
        item.setOrder(order);
        payment.setOrder(order);
    }

    @Test
    void getAllOrders_shouldReturnPage() {
        Page<Order> page = new PageImpl<>(List.of(order), PageRequest.of(0, 10), 1);
        when(orderRepository.findAllWithOrderItems(any())).thenReturn(page);
        when(orderMapper.orderToOrderResponseDto(order)).thenReturn(new OrderResponseDto());

        PaginationResponseDto<OrderResponseDto> result =
                orderService.getAllOrders(new PaginationRequestDto(0, 10), null);

        assertThat(result.getItems()).hasSize(1);
    }

    @Test
    void updateStatusOrder_shouldSetPaymentStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var dto = orderService.updateStatusOrderById(1L, "completed");
        assertThat(dto.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(order.getPayment().getStatus()).isEqualTo(PaymentStatus.COMPLETED);
    }

    @Test
    void getOrderById_shouldThrowWhenUserMismatch() {
        when(orderRepository.findByIdWithOrderItems(1L)).thenReturn(Optional.of(order));
        User other = User.builder()
                .id("u2")
                .username("other")
                .role(Role.USER)
                .isDeleted(false)
                .build();
        when(userRepository.findByUsernameAndIsDeletedFalse("other"))
                .thenReturn(Optional.of(other));

        assertThatThrownBy(() -> orderService.getOrderById(1L, "other"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getOrderById_shouldReturnDtoForOwner() {
        when(orderRepository.findByIdWithOrderItems(1L)).thenReturn(Optional.of(order));
        when(userRepository.findByUsernameAndIsDeletedFalse(user.getUsername()))
                .thenReturn(Optional.of(user));
        when(orderMapper.orderToOrderResponse(order)).thenReturn(new OrderResponseDto());

        OrderResponseDto dto = orderService.getOrderById(1L, user.getUsername());
        assertThat(dto).isNotNull();
    }

    @Test
    void updateStatusOrder_shouldThrowOnInvalidStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        assertThatThrownBy(() -> orderService.updateStatusOrderById(1L, "unknown"))
                .isInstanceOf(InvalidDataException.class);
    }
}
