package com.Hqm.order.controller;

import com.Hqm.api.dto.order.CartAddOrUpdateDTO;
import com.Hqm.api.vo.order.CartListVO;
import com.Hqm.common.result.Result;
import com.Hqm.order.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping
    public Result<String> add(@RequestHeader("X-User-Id") Long userId,
                              @Valid @RequestBody CartAddOrUpdateDTO request) {
        cartService.addItem(userId, request);
        return Result.success();
    }

    @PutMapping
    public Result<String> update(@RequestHeader("X-User-Id") Long userId,
                                 @Valid @RequestBody CartAddOrUpdateDTO request) {
        cartService.updateItem(userId, request);
        return Result.success();
    }

    @DeleteMapping("/{productId}")
    public Result<String> remove(@RequestHeader("X-User-Id") Long userId,
                                 @PathVariable("productId") Long productId) {
        cartService.removeItem(userId, productId);
        return Result.success();
    }

    @DeleteMapping("/clear")
    public Result<String> clear(@RequestHeader("X-User-Id") Long userId) {
        cartService.clear(userId);
        return Result.success();
    }

    @GetMapping
    public Result<CartListVO> list(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(cartService.list(userId));
    }
}
