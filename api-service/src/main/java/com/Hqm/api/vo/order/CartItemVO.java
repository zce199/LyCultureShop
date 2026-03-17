package com.Hqm.api.vo.order;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemVO {

    private Long productId;
    private String productName;
    private String image;
    private String imageUrl;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalPrice;
    private Integer productType;
}
