package com.Hqm.order.service;

import com.Hqm.api.dto.order.CartAddOrUpdateDTO;
import com.Hqm.api.vo.order.CartListVO;

public interface CartService {

    void addItem(Long userId, CartAddOrUpdateDTO request);

    void updateItem(Long userId, CartAddOrUpdateDTO request);

    void removeItem(Long userId, Long productId);

    void clear(Long userId);

    CartListVO list(Long userId);
}
