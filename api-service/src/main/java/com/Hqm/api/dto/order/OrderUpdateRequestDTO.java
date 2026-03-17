package com.Hqm.api.dto.order;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderUpdateRequestDTO {

    private BigDecimal totalPrice;
    private Integer status;
    private String type;
    private String address;
}
