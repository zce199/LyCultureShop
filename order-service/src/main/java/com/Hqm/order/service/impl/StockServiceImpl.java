package com.Hqm.order.service.impl;

import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.order.bean.Product;
import com.Hqm.order.mapper.ProductMapper;
import com.Hqm.order.service.StockService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;

@Service
public class StockServiceImpl implements StockService {

    private final ProductMapper productMapper;

    public StockServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public void deductStock(Long productId, int quantity) {
        if (productId == null || quantity <= 0) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        int updated = productMapper.update(null,
                new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, productId)
                        .ge(Product::getStock, quantity)
                        .setSql("stock = stock - " + quantity));
        if (updated == 0) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
    }

    @Override
    public void rollbackStock(Long productId, int quantity) {
        if (productId == null || quantity <= 0) {
            return;
        }
        productMapper.update(null,
                new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, productId)
                        .setSql("stock = stock + " + quantity));
    }
}
