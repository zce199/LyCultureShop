package com.Hqm.order.mapper;

import com.Hqm.order.bean.OrderItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 订单明细表 Mapper 接口
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

}
