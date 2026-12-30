package com.bookstore.model;

import java.math.BigDecimal;

public class OrderItem {

    public Integer orderItemId;
    public Integer orderId;
    public Integer bookId;
    public String title;
    public Integer quantity;
    public BigDecimal unitPrice;
    public BigDecimal subtotal;
}