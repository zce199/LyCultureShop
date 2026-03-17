package com.Hqm.product.service;

import com.Hqm.product.bean.Category;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 商品分类表 服务类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
public interface CategoryService extends IService<Category> {
    // 查询所有一级分类
    List<Category> listLevel1();

    // 根据一级分类查询二级分类
    List<Category> listChildren(Long parentId);

}
