package com.Hqm.order.service.impl;

import com.Hqm.api.dto.order.OrderCreateRequestDTO;
import com.Hqm.api.dto.order.OrderUpdateRequestDTO;
import com.Hqm.api.vo.order.OrderDetailVO;
import com.Hqm.api.vo.order.OrderItemVO;
import com.Hqm.api.vo.order.OrderListVO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.common.result.PageResult;
import com.Hqm.order.bean.Order;
import com.Hqm.order.bean.OrderItem;
import com.Hqm.order.bean.Product;
import com.Hqm.order.service.StockService;
import com.Hqm.order.mq.OrderTimeoutPublisher;
import com.Hqm.order.mapper.OrderItemMapper;
import com.Hqm.order.mapper.OrderMapper;
import com.Hqm.order.mapper.ProductMapper;
import com.Hqm.order.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <p>
 * 订单表 服务实现类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private static final String CART_KEY_PREFIX = "cart:";
    private static final String ORDER_TYPE_NORMAL = "NORMAL";
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_CANCELLED = 4;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private OrderTimeoutPublisher orderTimeoutPublisher;

    @Autowired
    private StockService stockService;

    @Override
    @Transactional
    public Long create(Long userId, OrderCreateRequestDTO request) {
        if (userId == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED);
        }
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }

        Map<Long, Integer> quantityMap = mergeItems(request.getItems());
        List<Product> products = productMapper.selectBatchIds(quantityMap.keySet());
        if (products.size() != quantityMap.size()) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            Product product = productMap.get(entry.getKey());
            if (product == null || product.getStatus() == null || product.getStatus() == 0) {
                throw new BusinessException(StatusCode.NOT_FOUND);
            }
            Integer quantity = entry.getValue();
            if (quantity == null || quantity <= 0) {
                throw new BusinessException(StatusCode.PARAM_ERROR);
            }

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));
            totalPrice = totalPrice.add(lineTotal);

            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductPrice(product.getPrice());
            item.setQuantity(quantity);
            item.setTotalPrice(lineTotal);
            orderItems.add(item);
        }

        for (Map.Entry<Long, Integer> entry : quantityMap.entrySet()) {
            stockService.deductStock(entry.getKey(), entry.getValue());
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setStatus(STATUS_PENDING);
        order.setType(ORDER_TYPE_NORMAL);
        order.setAddress(request.getAddress());
        order.setCreateTime(LocalDateTime.now());

        orderMapper.insert(order);
        Long orderId = order.getId();
        for (OrderItem item : orderItems) {
            item.setOrderId(orderId);
        }
        if (!orderItems.isEmpty()) {
            orderItems.forEach(orderItemMapper::insert);
        }
        clearCartItems(userId, quantityMap);
        orderTimeoutPublisher.sendOrderDelay(orderId);
        return orderId;
    }

    @Override
    public PageResult<OrderListVO> page(Long userId, Integer status, long pageNum, long pageSize) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Order> orderPage =
                orderMapper.selectPage(page, wrapper);

        List<OrderListVO> records = orderPage.getRecords().stream()
                .map(this::toListVO)
                .collect(Collectors.toList());
        return new PageResult<>(pageNum, pageSize, orderPage.getTotal(), records);
    }

    @Override
    public OrderDetailVO detail(Long userId, Long orderId) {
        if (orderId == null) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }
        if (userId != null && !Objects.equals(order.getUserId(), userId)) {
            throw new BusinessException(StatusCode.FORBIDDEN);
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new QueryWrapper<OrderItem>().eq("order_id", orderId));

        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        vo.setItems(items.stream().map(this::toItemVO).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void update(Long orderId, OrderUpdateRequestDTO request) {
        if (orderId == null || request == null) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        Order order = new Order();
        order.setId(orderId);
        order.setTotalPrice(request.getTotalPrice());
        order.setStatus(request.getStatus());
        order.setType(request.getType());
        order.setAddress(request.getAddress());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void delete(Long orderId) {
        if (orderId == null) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        orderItemMapper.delete(new QueryWrapper<OrderItem>().eq("order_id", orderId));
        orderMapper.deleteById(orderId);
    }

    @Override
    public int cancelExpiredOrders(LocalDateTime expireBefore) {
        if (expireBefore == null) {
            return 0;
        }
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getStatus, STATUS_PENDING)
                .le(Order::getCreateTime, expireBefore)
                .set(Order::getStatus, STATUS_CANCELLED)
                .set(Order::getUpdateTime, LocalDateTime.now());
        return orderMapper.update(null, wrapper);
    }

    @Override
    @Transactional
    public boolean cancelById(Long orderId, String reason) {
        if (orderId == null) {
            return false;
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() == null || order.getStatus() != STATUS_PENDING) {
            return false;
        }
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .eq(Order::getStatus, STATUS_PENDING)
                .set(Order::getStatus, STATUS_CANCELLED)
                .set(Order::getUpdateTime, LocalDateTime.now());
        int updated = orderMapper.update(null, wrapper);
        if (updated > 0) {
            rollbackStock(orderId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public void cancelByUser(Long userId, Long orderId) {
        if (userId == null || orderId == null) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }
        if (!Objects.equals(order.getUserId(), userId)) {
            throw new BusinessException(StatusCode.FORBIDDEN);
        }
        if (order.getStatus() == null || order.getStatus() != STATUS_PENDING) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        boolean cancelled = cancelById(orderId, "USER_CANCEL");
        if (!cancelled) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
    }

    private Map<Long, Integer> mergeItems(List<OrderCreateRequestDTO.OrderCreateItemDTO> items) {
        Map<Long, Integer> map = new HashMap<>();
        for (OrderCreateRequestDTO.OrderCreateItemDTO item : items) {
            if (item == null || item.getProductId() == null || item.getQuantity() == null) {
                throw new BusinessException(StatusCode.PARAM_ERROR);
            }
            int quantity = item.getQuantity();
            if (quantity <= 0) {
                throw new BusinessException(StatusCode.PARAM_ERROR);
            }
            map.merge(item.getProductId(), quantity, Integer::sum);
        }
        return map;
    }

    private void clearCartItems(Long userId, Map<Long, Integer> quantityMap) {
        if (userId == null || quantityMap == null || quantityMap.isEmpty()) {
            return;
        }
        String key = CART_KEY_PREFIX + userId;
        Object[] fields = quantityMap.keySet().stream()
                .map(String::valueOf)
                .toArray();
        redisTemplate.opsForHash().delete(key, fields);
    }

    private void rollbackStock(Long orderId) {
        List<OrderItem> items = orderItemMapper.selectList(
                new QueryWrapper<OrderItem>().eq("order_id", orderId));
        for (OrderItem item : items) {
            if (item.getProductId() == null || item.getQuantity() == null) {
                continue;
            }
            stockService.rollbackStock(item.getProductId(), item.getQuantity());
        }
    }

    private String generateOrderNo() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private OrderListVO toListVO(Order order) {
        OrderListVO vo = new OrderListVO();
        BeanUtils.copyProperties(order, vo);
        return vo;
    }

    private OrderItemVO toItemVO(OrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }
}
