package com.Hqm.product.controller;

import com.Hqm.api.vo.product.ProductDetailVO;
import com.Hqm.api.vo.product.ProductListVO;
import com.Hqm.common.result.PageResult;
import com.Hqm.common.result.Result;
import com.Hqm.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * <p>
 * 商品表 前端控制器
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 商品分页列表（首页 / 分类页）
     */
    @GetMapping("/list")
    public Result<PageResult<ProductListVO>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "2") Long pageSize) {
        return Result.success(productService.list(categoryId, pageNum, pageSize));
    }

    /**
     * 商品详情
     */
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(productService.getDetail(id));
    }
}

