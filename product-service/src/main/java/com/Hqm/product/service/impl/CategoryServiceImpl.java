package com.Hqm.product.service.impl;

import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.product.bean.Category;
import com.Hqm.product.mapper.CategoryMapper;
import com.Hqm.product.service.CategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 商品分类表 服务实现类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${cache.ttl.category-seconds:3600}")
    private long categoryCacheSeconds;

    @Override
    public List<Category> listLevel1() {
        String cacheKey = "category:level1";
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List<?> cachedList && !cachedList.isEmpty()) {
            @SuppressWarnings("unchecked")
            List<Category> categories = (List<Category>) cachedList;
            return categories;
        }
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getParentId, 0)
                        .eq(Category::getStatus, 1)
        );
        if (categories == null || categories.isEmpty()) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }
        redisTemplate.opsForValue().set(cacheKey, categories, categoryCacheSeconds, java.util.concurrent.TimeUnit.SECONDS);
        return categories;
    }

    @Override
    public List<Category> listChildren(Long parentId) {
        if (parentId == null || parentId <= 0) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }
        String cacheKey = "category:children:" + parentId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof List<?> cachedList && !cachedList.isEmpty()) {
            @SuppressWarnings("unchecked")
            List<Category> categories = (List<Category>) cachedList;
            return categories;
        }
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getParentId, parentId)
                        .eq(Category::getStatus, 1)
        );
        if (categories == null || categories.isEmpty()) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }
        redisTemplate.opsForValue().set(cacheKey, categories, categoryCacheSeconds, java.util.concurrent.TimeUnit.SECONDS);
        return categories;
    }
}
