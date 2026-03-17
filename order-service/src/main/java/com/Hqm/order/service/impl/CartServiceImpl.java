package com.Hqm.order.service.impl;

import com.Hqm.api.dto.order.CartAddOrUpdateDTO;
import com.Hqm.api.vo.order.CartItemVO;
import com.Hqm.api.vo.order.CartListVO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.order.bean.Product;
import com.Hqm.order.mapper.ProductMapper;
import com.Hqm.order.service.CartService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private static final String CART_KEY_PREFIX = "cart:";
    private static final int MAX_CART_QUANTITY = 999;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProductMapper productMapper;

    @Value("${file.preview-base-url:http://localhost:9010/api/file/preview}")
    private String previewBaseUrl;

    @Override
    public void addItem(Long userId, CartAddOrUpdateDTO request) {
        validateQuantity(request.getQuantity());
        Long productId = request.getProductId();
        loadProduct(productId);

        String key = cartKey(userId);
        Integer current = (Integer) redisTemplate.opsForHash().get(key, hashKey(productId));
        if (current != null) {
            throw new BusinessException(StatusCode.CART_ITEM_EXISTS);
        }
        redisTemplate.opsForHash().put(key, hashKey(productId), request.getQuantity());
    }

    @Override
    public void updateItem(Long userId, CartAddOrUpdateDTO request) {
        validateQuantity(request.getQuantity());
        Long productId = request.getProductId();
        loadProduct(productId);

        String key = cartKey(userId);
        redisTemplate.opsForHash().put(key, hashKey(productId), request.getQuantity());
    }

    @Override
    public void removeItem(Long userId, Long productId) {
        String key = cartKey(userId);
        redisTemplate.opsForHash().delete(key, hashKey(productId));
    }

    @Override
    public void clear(Long userId) {
        redisTemplate.delete(cartKey(userId));
    }

    @Override
    public CartListVO list(Long userId) {
        String key = cartKey(userId);
        Map<Object, Object> rawMap = redisTemplate.opsForHash().entries(key);

        List<CartItemVO> items = new ArrayList<>();
        int totalQuantity = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;

        if (!rawMap.isEmpty()) {
            Map<Long, Integer> quantityMap = rawMap.entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> Long.valueOf(String.valueOf(entry.getKey())),
                            entry -> (Integer) entry.getValue()
                    ));

            List<Product> products = productMapper.selectList(
                    new QueryWrapper<Product>()
                            .in("id", quantityMap.keySet())
            );

            for (Product product : products) {
                Integer quantity = quantityMap.get(product.getId());
                if (quantity == null || quantity <= 0) {
                    continue;
                }

                CartItemVO item = new CartItemVO();
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setImage(product.getImage());
                item.setImageUrl(buildImageUrl(product.getImage()));
                item.setPrice(product.getPrice());
                item.setQuantity(quantity);
                item.setProductType(product.getProductType());

                BigDecimal lineTotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(quantity));
                item.setTotalPrice(lineTotal);
                items.add(item);

                totalQuantity += quantity;
                totalPrice = totalPrice.add(lineTotal);
            }

            cleanupStaleEntries(key, quantityMap, products);
        }

        CartListVO vo = new CartListVO();
        vo.setItems(items);
        vo.setTotalQuantity(totalQuantity);
        vo.setTotalPrice(totalPrice);
        return vo;
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0 || quantity > MAX_CART_QUANTITY) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
    }

    private Product loadProduct(Long productId) {
        if (productId == null) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() == 0) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }
        return product;
    }

    private String cartKey(Long userId) {
        if (userId == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED);
        }
        return CART_KEY_PREFIX + userId;
    }

    private String hashKey(Long productId) {
        return String.valueOf(productId);
    }

    private String buildImageUrl(String objectName) {
        if (objectName == null || objectName.isBlank()) {
            return null;
        }
        if (previewBaseUrl.endsWith("/")) {
            return previewBaseUrl + objectName;
        }
        return previewBaseUrl + "/" + objectName;
    }

    private void cleanupStaleEntries(String key,
                                     Map<Long, Integer> quantityMap,
                                     List<Product> products) {
        if (quantityMap.isEmpty()) {
            return;
        }
        if (products.isEmpty()) {
            redisTemplate.delete(key);
            return;
        }
        for (Product product : products) {
            quantityMap.remove(product.getId());
        }
        if (quantityMap.isEmpty()) {
            return;
        }
        List<Object> staleKeys = new ArrayList<>();
        for (Long productId : quantityMap.keySet()) {
            staleKeys.add(String.valueOf(productId));
        }
        redisTemplate.opsForHash().delete(key, staleKeys.toArray());
    }
}
