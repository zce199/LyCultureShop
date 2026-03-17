package com.Hqm.api.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequestDTO {

    @NotBlank(message = "收货地址不能为空")
    private String address;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderCreateItemDTO> items;

    @Data
    public static class OrderCreateItemDTO {

        @NotNull(message = "商品ID不能为空")
        private Long productId;

        @NotNull(message = "商品数量不能为空")
        private Integer quantity;
    }
}
