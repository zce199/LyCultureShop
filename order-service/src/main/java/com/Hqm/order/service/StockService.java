package com.Hqm.order.service;

public interface StockService {

    void deductStock(Long productId, int quantity);

    void rollbackStock(Long productId, int quantity);
}
