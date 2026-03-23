package com.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.Result;
import com.mall.dto.ReviewAddDTO;
import com.mall.entity.Review;
import com.mall.interceptor.AuthInterceptor;
import com.mall.service.ReviewService;
import com.mall.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "商品评价", description = "评价发布、查询、删除")
@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "发布评价", description = "需要登录 Token；订单状态必须为已完成；同订单同商品只能评价一次")
    @PostMapping
    public Result<ReviewVO> addReview(@Valid @RequestBody ReviewAddDTO dto) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(reviewService.addReview(userId, dto));
    }

    @Operation(summary = "商品评价分页列表", description = "无需登录，按时间倒序")
    @GetMapping("/product/{productId}")
    public Result<IPage<ReviewVO>> getProductReviews(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        return Result.success(reviewService.getProductReviews(productId, page));
    }

    @Operation(summary = "我的评价列表", description = "需要登录 Token，含商品名称和图片")
    @GetMapping("/my")
    public Result<IPage<ReviewVO>> getMyReviews(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        Page<Review> page = new Page<>(pageNum, pageSize);
        return Result.success(reviewService.getMyReviews(userId, page));
    }

    @Operation(summary = "删除评价", description = "需要登录 Token，只能删除自己的评价")
    @DeleteMapping("/{reviewId}")
    public Result<?> deleteReview(
            @Parameter(description = "评价ID") @PathVariable Long reviewId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        reviewService.deleteReview(userId, reviewId);
        return Result.success();
    }
}
