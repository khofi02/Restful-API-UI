package com.bookstore.dto;

import java.math.BigDecimal;

public class OrderItemResponseDTO {

    public Integer orderItemId;
    public Integer bookId;
    public String title;
    public Integer quantity;
    public BigDecimal unitPrice;
    public BigDecimal subtotal;
}