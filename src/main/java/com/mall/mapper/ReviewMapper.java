package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.entity.Review;
import com.mall.vo.ReviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    /**
     * 分页查询商品评价（联表取用户昵称、头像）
     */
    IPage<ReviewVO> selectPageByProductId(Page<Review> page, @Param("productId") Long productId);

    /**
     * 分页查询我的评价（联表取商品名称、主图）
     */
    IPage<ReviewVO> selectPageByUserId(Page<Review> page, @Param("userId") Long userId);

    /**
     * 更新商品平均评分和评价数
     */
    void updateProductRating(@Param("productId") Long productId);
}
