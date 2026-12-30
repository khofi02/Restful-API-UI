package com.bookstore.repository;

import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;

import java.util.List;

public interface OrderRepository {

    List<Order> getAllOrders();

    Order getOrderById(Integer orderId);

    List<OrderItem> getOrderItems(Integer orderId);

    boolean updateOrderStatus(Integer orderId, String status);
}