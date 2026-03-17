package com.Hqm.order.service;

import com.Hqm.api.dto.order.OrderCreateRequestDTO;
import com.Hqm.api.dto.order.OrderUpdateRequestDTO;
import com.Hqm.api.vo.order.OrderDetailVO;
import com.Hqm.api.vo.order.OrderListVO;
import com.Hqm.common.result.PageResult;
import com.Hqm.order.bean.Order;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 订单表 服务类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
public interface OrderService extends IService<Order> {

    Long create(Long userId, OrderCreateRequestDTO request);

    PageResult<OrderListVO> page(Long userId, Integer status, long pageNum, long pageSize);

    OrderDetailVO detail(Long userId, Long orderId);

    void update(Long orderId, OrderUpdateRequestDTO request);

    void delete(Long orderId);

    int cancelExpiredOrders(java.time.LocalDateTime expireBefore);

    boolean cancelById(Long orderId, String reason);

    void cancelByUser(Long userId, Long orderId);

}
