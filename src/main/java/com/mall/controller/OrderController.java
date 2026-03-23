package com.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.Result;
import com.mall.dto.OrderCreateDTO;
import com.mall.entity.Order;
import com.mall.interceptor.AuthInterceptor;
import com.mall.service.OrderService;
import com.mall.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "订单管理", description = "订单创建、查询、状态变更")
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "创建订单", description = "需要登录 Token")
    @PostMapping("/create")
    public Result<OrderVO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(orderService.createOrder(userId, dto));
    }

    @Operation(summary = "订单详情", description = "需要登录 Token")
    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(orderService.getOrderDetail(userId, orderId));
    }

    @Operation(summary = "订单分页列表", description = "需要登录 Token")
    @GetMapping("/list")
    public Result<IPage<OrderVO>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        Page<Order> page = new Page<>(pageNum, pageSize);
        return Result.success(orderService.getUserOrderList(userId, page, status));
    }

    @Operation(summary = "取消订单", description = "需要登录 Token")
    @PutMapping("/{orderId}/cancel")
    public Result<?> cancel(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        orderService.cancelOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "支付订单（模拟）", description = "需要登录 Token")
    @PutMapping("/{orderId}/pay")
    public Result<?> pay(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        orderService.payOrder(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "确认收货", description = "需要登录 Token")
    @PutMapping("/{orderId}/receive")
    public Result<?> receive(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        orderService.confirmReceive(userId, orderId);
        return Result.success();
    }

    @Operation(summary = "删除订单", description = "需要登录 Token")
    @DeleteMapping("/{orderId}")
    public Result<?> delete(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        orderService.deleteOrder(userId, orderId);
        return Result.success();
    }
}
