package com.Hqm.product.controller;

import com.Hqm.product.bean.Category;
import com.Hqm.product.service.CategoryService;
import com.Hqm.common.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 商品分类表 前端控制器
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@RestController
@RequestMapping("/category")
public class CategoryController {
    @Autowired
    private CategoryService categoryService;

    // 一级分类（首页栏目）
    @GetMapping("/level1")
    public Result<List<Category>> level1() {
        return Result.success(categoryService.listLevel1());
    }

    // 二级分类（栏目内 Tabs）
    @GetMapping("/children")
    public Result<List<Category>> children(@RequestParam Long parentId) {
        return Result.success(categoryService.listChildren(parentId));
    }
}
