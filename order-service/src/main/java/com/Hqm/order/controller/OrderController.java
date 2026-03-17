package com.Hqm.order.controller;

import com.Hqm.api.dto.order.OrderCreateRequestDTO;
import com.Hqm.api.dto.order.OrderUpdateRequestDTO;
import com.Hqm.common.result.Result;
import com.Hqm.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 订单表 前端控制器
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Long> create(@RequestHeader("X-User-Id") Long userId,
                               @Valid @RequestBody OrderCreateRequestDTO request) {
        return Result.success(orderService.create(userId, request));
    }

    /**
     * 更新订单（基础）
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable("id") Long id,
                                 @RequestBody OrderUpdateRequestDTO request) {
        orderService.update(id, request);
        return Result.success();
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable("id") Long id) {
        orderService.delete(id);
        return Result.success();
    }

    /**
     * 用户取消订单
     */
    @PostMapping("/{id}/cancel")
    public Result<String> cancel(@RequestHeader("X-User-Id") Long userId,
                                 @PathVariable("id") Long id) {
        orderService.cancelByUser(userId, id);
        return Result.success();
    }
}
