package com.Hqm.product.service;

import com.Hqm.api.dto.product.ProductCreateDTO;
import com.Hqm.api.vo.product.ProductDetailVO;
import com.Hqm.api.vo.product.ProductListVO;
import com.Hqm.common.result.PageResult;

/**
 * <p>
 * 商品表 服务类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
public interface ProductService {

    /**
     * 商品分页列表
     */
    PageResult<ProductListVO> list(Long categoryId, long pageNum, long pageSize);

    /**
     * 商品详情
     */
    ProductDetailVO getDetail(Long id);

    /**
     * 新增商品（后台）
     */
    void create(ProductCreateDTO dto);

    /**
     * 上下架
     */
    void changeStatus(Long id, Integer status);
}

