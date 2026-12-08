package com.foodorder.service;

import com.foodorder.api.OrderDtos.CreateOrderRequest;
import com.foodorder.api.OrderDtos.OrderItemRequest;
import com.foodorder.model.OrderEntity;
import com.foodorder.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {
    private OrderRepository orderRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        orderService = new OrderService(orderRepository);
    }

    @Test
    void calculatesTotalFromServerMenuPrices() {
        when(orderRepository.save(org.mockito.ArgumentMatchers.any(OrderEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CreateOrderRequest request = new CreateOrderRequest(
                "Aanya Sharma",
                "9876543210",
                "1 Main Street",
                List.of(new OrderItemRequest("Pizza", 2), new OrderItemRequest("Burger", 1))
        );

        var response = orderService.createOrder(request);

        assertEquals(new BigDecimal("620.00"), response.totalAmount());
        assertEquals(new BigDecimal("250.00"), response.items().get(0).price());
        assertEquals(new BigDecimal("500.00"), response.items().get(0).subtotal());
        verify(orderRepository).save(org.mockito.ArgumentMatchers.any(OrderEntity.class));
    }

    @Test
    void rejectsItemsThatAreNotInTheServerMenu() {
        CreateOrderRequest request = new CreateOrderRequest(
                "Aanya Sharma",
                "9876543210",
                "1 Main Street",
                List.of(new OrderItemRequest("Unknown item", 1))
        );

        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(request));
        verify(orderRepository, never()).save(org.mockito.ArgumentMatchers.any(OrderEntity.class));
    }
}
