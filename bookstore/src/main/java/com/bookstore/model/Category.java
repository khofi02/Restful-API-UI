package com.bookstore.model;

import java.time.LocalDateTime;

public class Category {
    public Integer categoryId;
    public String categoryName;
    public String description;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public Integer createdBy;
}