package com.Hqm.api.dto.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductCreateDTO {

    private String name;
    private String image;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Long categoryId;
    private Integer productType;
}
