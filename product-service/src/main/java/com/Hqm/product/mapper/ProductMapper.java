package com.Hqm.product.mapper;

import com.Hqm.product.bean.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 商品表 Mapper 接口
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status);

}
