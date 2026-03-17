package com.Hqm.api.vo.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDetailVO {

    private Long id;

    private String name;

    private String image;

    private String imageUrl;

    private String description;

    private BigDecimal price;

    // 商品形态
    private Integer productType;

    // 分类信息
    private Long categoryId;
    private String categoryName;
}
