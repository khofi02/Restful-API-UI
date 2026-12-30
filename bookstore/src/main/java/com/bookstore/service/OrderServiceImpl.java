package com.bookstore.service;

import com.bookstore.dto.OrderResponseDTO;
import com.bookstore.dto.OrderDetailResponseDTO;
import com.bookstore.dto.OrderItemResponseDTO;
import com.bookstore.dto.UpdateOrderStatusRequestDTO;
import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import com.bookstore.repository.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class OrderServiceImpl implements OrderService {

    @Inject
    OrderRepository orderRepository;

    @Override
    public List<OrderResponseDTO> getAllOrders() {
        List<Order> orders = orderRepository.getAllOrders();

        return orders.stream().map(order -> {
            OrderResponseDTO dto = new OrderResponseDTO();

            dto.orderId = order.orderId;
            dto.userId = order.userId;
            dto.customerName = order.customerName;
            dto.customerEmail = order.customerEmail;
            dto.customerPhone = order.customerPhone;
            dto.shippingAddress = order.shippingAddress;
            dto.totalAmount = order.totalAmount;
            dto.paymentMethod = order.paymentMethod;
            dto.orderStatus = order.orderStatus;
            dto.createdAt = order.createdAt;
            dto.updatedAt = order.updatedAt;

            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public OrderDetailResponseDTO getOrderDetail(Integer orderId) {
        Order order = orderRepository.getOrderById(orderId);

        if (order == null) {
            return null;
        }

        List<OrderItem> items =
                orderRepository.getOrderItems(orderId);

        OrderDetailResponseDTO dto =
                new OrderDetailResponseDTO();

        dto.orderId = order.orderId;
        dto.userId = order.userId;
        dto.customerName = order.customerName;
        dto.customerEmail = order.customerEmail;
        dto.customerPhone = order.customerPhone;
        dto.shippingAddress = order.shippingAddress;
        dto.totalAmount = order.totalAmount;
        dto.paymentMethod = order.paymentMethod;
        dto.orderStatus = order.orderStatus;
        dto.createdAt = order.createdAt;
        dto.updatedAt = order.updatedAt;

        dto.items = items.stream().map(item -> {
            OrderItemResponseDTO itemDTO =
                    new OrderItemResponseDTO();

            itemDTO.orderItemId = item.orderItemId;
            itemDTO.bookId = item.bookId;
            itemDTO.title = item.title;
            itemDTO.quantity = item.quantity;
            itemDTO.unitPrice = item.unitPrice;
            itemDTO.subtotal = item.subtotal;

            return itemDTO;
        }).toList();

        return dto;
    }

    @Override
    public boolean updateOrderStatus(
            Integer orderId,
            UpdateOrderStatusRequestDTO request
    ) {
        if (request == null || request.orderStatus == null
                || request.orderStatus.isBlank()) {
            throw new IllegalArgumentException(
                    "Status pesanan tidak boleh kosong"
            );
        }

        String status = request.orderStatus.trim().toLowerCase();

        Set<String> allowedStatuses = Set.of(
                "pending",
                "processing",
                "shipped",
                "completed",
                "cancelled"
        );

        if (!allowedStatuses.contains(status)) {
            throw new IllegalArgumentException(
                    "Status tidak valid. Gunakan pending, processing, shipped, completed, atau cancelled"
            );
        }

        if (orderRepository.getOrderById(orderId) == null) {
            return false;
        }

        return orderRepository.updateOrderStatus(
                orderId,
                status
        );
    }
}
