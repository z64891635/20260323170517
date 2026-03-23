package com.mall.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.ResultCode;
import com.mall.dto.ProductDTO;
import com.mall.entity.Product;
import com.mall.exception.BusinessException;
import com.mall.mapper.ProductMapper;
import com.mall.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public IPage<Product> pageList(Page<Product> page, Long categoryId, String keyword,
                                   BigDecimal minPrice, BigDecimal maxPrice, String orderBy) {
        return baseMapper.selectPageByCategoryId(page, categoryId, keyword, minPrice, maxPrice, orderBy);
    }

    @Override
    public Product getProductDetail(Long id) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST, "商品不存在");
        }
        return product;
    }

    @Override
    public Product saveProduct(ProductDTO dto) {
        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setSales(0);
        save(product);
        return product;
    }

    @Override
    public void updateProduct(Long id, ProductDTO dto) {
        Product product = getById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST, "商品不存在");
        }
        BeanUtils.copyProperties(dto, product);
        product.setId(id);
        updateById(product);
    }

    @Override
    public void deleteProduct(Long id) {
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        updateById(product);
    }
}
