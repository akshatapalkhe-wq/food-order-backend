package com.foodorder.service;

import com.foodorder.api.OrderDtos.CreateOrderRequest;
import com.foodorder.api.OrderDtos.OrderItemRequest;
import com.foodorder.api.OrderDtos.OrderItemResponse;
import com.foodorder.api.OrderDtos.OrderResponse;
import com.foodorder.model.OrderEntity;
import com.foodorder.model.OrderItemEntity;
import com.foodorder.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class OrderService {
    private static final Map<String, BigDecimal> MENU_PRICES = Map.of(
            "pizza", new BigDecimal("250.00"),
            "burger", new BigDecimal("120.00"),
            "pasta", new BigDecimal("180.00")
    );

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItemEntity> orderItems = new ArrayList<>();
        for (OrderItemRequest itemRequest : request.items()) {
            String itemName = itemRequest.itemName().trim();
            BigDecimal unitPrice = MENU_PRICES.get(itemName.toLowerCase(Locale.ROOT));
            if (unitPrice == null) {
                throw new IllegalArgumentException("Unknown menu item: " + itemName);
            }

            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
            total = total.add(subtotal);
            orderItems.add(new OrderItemEntity(itemName, itemRequest.quantity(), unitPrice, subtotal));
        }

        OrderEntity order = new OrderEntity(
                request.customerName().trim(),
                request.mobileNumber(),
                request.deliveryAddress().trim(),
                total,
                "PLACED"
        );
        orderItems.forEach(order::addItem);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(long id) {
        return orderRepository.findWithItemsById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private OrderResponse toResponse(OrderEntity order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getItemName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getMobileNumber(),
                order.getDeliveryAddress(),
                order.getTotalAmount(),
                order.getStatus(),
                items
        );
    }

    public static class OrderNotFoundException extends RuntimeException {
        public OrderNotFoundException(long id) {
            super("Order " + id + " was not found.");
        }
    }
}
