package com.bookstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderResponseDTO {
    public Integer orderId;
    public Integer userId;
    public String customerName;
    public String customerEmail;
    public String customerPhone;
    public String shippingAddress;
    public BigDecimal totalAmount;
    public String paymentMethod;
    public String orderStatus;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}