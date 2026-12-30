package com.bookstore.service;

import com.bookstore.dto.OrderResponseDTO;
import com.bookstore.dto.OrderDetailResponseDTO;
import com.bookstore.dto.UpdateOrderStatusRequestDTO;

import java.util.List;

public interface OrderService {

    List<OrderResponseDTO> getAllOrders();

    OrderDetailResponseDTO getOrderDetail(Integer orderId);

    boolean updateOrderStatus(
            Integer orderId,
            UpdateOrderStatusRequestDTO request
    );
}