package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Book {

    public Integer bookId;
    public Integer categoryId;
    public String title;
    public String author;
    public String description;
    public BigDecimal price;
    public Integer stock;
    public String coverUrl;
    public LocalDateTime createdAt;
    public Integer createdBy;

}
