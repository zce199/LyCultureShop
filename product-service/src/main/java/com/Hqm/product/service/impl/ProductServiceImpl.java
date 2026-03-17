package com.Hqm.product.service.impl;

import com.Hqm.api.dto.product.ProductCreateDTO;
import com.Hqm.api.vo.product.ProductDetailVO;
import com.Hqm.api.vo.product.ProductListVO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.common.result.PageResult;
import com.Hqm.product.bean.Category;
import com.Hqm.product.bean.Product;
import com.Hqm.product.mapper.CategoryMapper;
import com.Hqm.product.mapper.ProductMapper;
import com.Hqm.product.service.ProductService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private CategoryMapper categoryMapper;

    @Value("${file.preview-base-url}")
    private String previewBaseUrl;

    @Override
    public PageResult<ProductListVO> list(Long categoryId, long pageNum, long pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        wrapper.orderByDesc("create_time");

        Page<Product> productPage = productMapper.selectPage(page, wrapper);
        List<Product> products = productPage.getRecords();
        Map<Long, String> categoryNameMap = loadCategoryNames(products);

        List<ProductListVO> result = new ArrayList<>();
        for (Product product : products) {
            ProductListVO vo = new ProductListVO();
            BeanUtils.copyProperties(product, vo);
            vo.setCategoryName(categoryNameMap.get(product.getCategoryId()));
            vo.setImageUrl(buildImageUrl(product.getImage()));
            result.add(vo);
        }

        return new PageResult<>(pageNum, pageSize, productPage.getTotal(), result);
    }

    private Map<Long, String> loadCategoryNames(List<Product> products) {
        Set<Long> categoryIds = products.stream()
                .map(Product::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        List<Category> categories = categoryMapper.selectBatchIds(categoryIds);
        return categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    @Override
    public ProductDetailVO getDetail(Long id) {
        Product product = productMapper.selectById(id);

        if (product == null || product.getStatus() == 0) {
            throw new BusinessException(StatusCode.NOT_FOUND);
        }

        ProductDetailVO vo = new ProductDetailVO();
        BeanUtils.copyProperties(product, vo);
        vo.setImageUrl(buildImageUrl(product.getImage()));

        Category category =
                categoryMapper.selectById(product.getCategoryId());
        if (category != null) {
            vo.setCategoryName(category.getName());
        }

        return vo;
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

    @Override
    public void create(ProductCreateDTO dto) {
        // 课程 / 定制商品，不需要库存
        if (dto.getProductType() == 2 || dto.getProductType() == 3) {
            dto.setStock(-1);
        }

        if (dto.getProductType() == 1 && dto.getStock() < 0) {
            throw new BusinessException(StatusCode.PARAM_ERROR);
        }

        Product product = new Product();
        BeanUtils.copyProperties(dto, product);

        productMapper.insert(product);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        productMapper.updateStatus(id, status);
    }
}
