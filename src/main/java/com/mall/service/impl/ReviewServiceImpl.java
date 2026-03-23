package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.ResultCode;
import com.mall.dto.ReviewAddDTO;
import com.mall.entity.Order;
import com.mall.entity.Review;
import com.mall.exception.BusinessException;
import com.mall.mapper.OrderMapper;
import com.mall.mapper.ReviewMapper;
import com.mall.service.ReviewService;
import com.mall.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewVO addReview(Long userId, ReviewAddDTO dto) {
        // 1. 校验订单归属
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该订单");
        }
        // 2. 校验订单状态（3=已完成）
        if (!Integer.valueOf(3).equals(order.getStatus())) {
            throw new BusinessException(ResultCode.ORDER_NOT_COMPLETED, "订单未完成，无法评价");
        }
        // 3. 校验是否已评价
        long count = lambdaQuery()
                .eq(Review::getOrderId, dto.getOrderId())
                .eq(Review::getProductId, dto.getProductId())
                .count();
        if (count > 0) {
            throw new BusinessException(ResultCode.REVIEW_ALREADY_EXIST, "该商品已评价，请勿重复提交");
        }
        // 4. 保存评价
        Review review = new Review();
        review.setUserId(userId);
        review.setOrderId(dto.getOrderId());
        review.setProductId(dto.getProductId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        save(review);

        // 5. 更新商品评分
        baseMapper.updateProductRating(dto.getProductId());

        // 6. 返回 VO
        IPage<ReviewVO> page = baseMapper.selectPageByUserId(new Page<>(1, 1), userId);
        return page.getRecords().stream()
                .filter(v -> v.getId().equals(review.getId()))
                .findFirst()
                .orElseGet(() -> {
                    ReviewVO vo = new ReviewVO();
                    vo.setId(review.getId());
                    vo.setUserId(userId);
                    vo.setProductId(dto.getProductId());
                    vo.setRating(dto.getRating());
                    vo.setContent(dto.getContent());
                    vo.setImages(dto.getImages());
                    vo.setCreateTime(review.getCreateTime());
                    return vo;
                });
    }

    @Override
    public IPage<ReviewVO> getProductReviews(Long productId, Page<Review> page) {
        return baseMapper.selectPageByProductId(page, productId);
    }

    @Override
    public IPage<ReviewVO> getMyReviews(Long userId, Page<Review> page) {
        return baseMapper.selectPageByUserId(page, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReview(Long userId, Long reviewId) {
        Review review = getById(reviewId);
        if (review == null) {
            throw new BusinessException(ResultCode.REVIEW_NOT_EXIST, "评价不存在");
        }
        if (!review.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权删除该评价");
        }
        removeById(reviewId);
        // 更新商品评分
        baseMapper.updateProductRating(review.getProductId());
    }
}
