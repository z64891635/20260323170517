package com.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.ReviewAddDTO;
import com.mall.entity.Review;
import com.mall.vo.ReviewVO;

public interface ReviewService extends IService<Review> {

    /** 发布评价 */
    ReviewVO addReview(Long userId, ReviewAddDTO dto);

    /** 商品评价分页列表（无需登录） */
    IPage<ReviewVO> getProductReviews(Long productId, Page<Review> page);

    /** 我的评价分页列表 */
    IPage<ReviewVO> getMyReviews(Long userId, Page<Review> page);

    /** 删除评价 */
    void deleteReview(Long userId, Long reviewId);
}
