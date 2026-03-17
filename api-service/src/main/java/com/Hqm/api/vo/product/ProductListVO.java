package com.Hqm.api.vo.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductListVO {

    private Long id;

    private String name;

    private String image;

    private String imageUrl;

    private BigDecimal price;

    // 商品形态：1-实体 2-课程 3-定制
    private Integer productType;

    // 分类信息
    private Long categoryId;
    private String categoryName;
}
