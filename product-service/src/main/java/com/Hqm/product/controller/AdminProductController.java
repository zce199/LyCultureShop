package com.Hqm.product.controller;

import com.Hqm.api.dto.product.ProductCreateDTO;
import com.Hqm.common.result.Result;
import com.Hqm.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: Hqm
 * @date: 2026/2/4 14:18
 */

@RestController
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    /**
     * 新增商品
     */
    @PostMapping
    public Result<String> create(@RequestBody ProductCreateDTO dto) {
        productService.create(dto);
        return Result.success();
    }

    /**
     * 上下架
     */
    @PutMapping("/{id}/status")
    public Result<String> changeStatus(@PathVariable("id") Long id,
                             @RequestParam Integer status) {
        productService.changeStatus(id, status);
        return Result.success();
    }
}
