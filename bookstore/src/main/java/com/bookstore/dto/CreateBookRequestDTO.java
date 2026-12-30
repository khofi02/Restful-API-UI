package com.bookstore.dto;

import java.math.BigDecimal;

public class CreateBookRequestDTO {

    public Integer categoryId;
    public String title;
    public String author;
    public String description;
    public BigDecimal price;
    public Integer stock;
    public String coverUrl;

}