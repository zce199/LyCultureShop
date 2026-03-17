package com.Hqm.api.vo.order;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartListVO {

    private List<CartItemVO> items;
    private Integer totalQuantity;
    private BigDecimal totalPrice;
}
