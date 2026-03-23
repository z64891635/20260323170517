package com.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.ProductDTO;
import com.mall.entity.Product;
import java.math.BigDecimal;

public interface ProductService extends IService<Product> {

    IPage<Product> pageList(Page<Product> page, Long categoryId, String keyword,
                            BigDecimal minPrice, BigDecimal maxPrice, String orderBy);

    Product getProductDetail(Long id);

    Product saveProduct(ProductDTO dto);

    void updateProduct(Long id, ProductDTO dto);

    void deleteProduct(Long id);

    void updateStatus(Long id, Integer status);
}
