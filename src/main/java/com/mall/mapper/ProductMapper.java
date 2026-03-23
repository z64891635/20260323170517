package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    IPage<Product> selectPageByCategoryId(Page<Product> page, @Param("categoryId") Long categoryId,
                                          @Param("keyword") String keyword,
                                          @Param("minPrice") java.math.BigDecimal minPrice,
                                          @Param("maxPrice") java.math.BigDecimal maxPrice,
                                          @Param("orderBy") String orderBy);
}
