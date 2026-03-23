package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.CartAddDTO;
import com.mall.interceptor.AuthInterceptor;
import com.mall.service.CartService;
import com.mall.vo.CartItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Tag(name = "购物车", description = "购物车增删改查")
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Operation(summary = "获取购物车列表", description = "需要登录 Token")
    @GetMapping("/list")
    public Result<List<CartItemVO>> list() {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(cartService.getCartList(userId));
    }

    @Operation(summary = "加入购物车", description = "需要登录 Token")
    @PostMapping("/add")
    public Result<?> add(@Valid @RequestBody CartAddDTO dto) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.addToCart(userId, dto);
        return Result.success();
    }

    @Operation(summary = "更新购物车商品数量", description = "需要登录 Token")
    @PutMapping("/{cartId}/quantity/{quantity}")
    public Result<?> updateQuantity(
            @Parameter(description = "购物车记录ID") @PathVariable Long cartId,
            @Parameter(description = "新数量") @PathVariable Integer quantity) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.updateQuantity(userId, cartId, quantity);
        return Result.success();
    }

    @Operation(summary = "删除购物车商品", description = "需要登录 Token")
    @DeleteMapping("/{cartId}")
    public Result<?> remove(@Parameter(description = "购物车记录ID") @PathVariable Long cartId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.removeFromCart(userId, cartId);
        return Result.success();
    }

    @Operation(summary = "清空购物车", description = "需要登录 Token")
    @DeleteMapping("/clear")
    public Result<?> clear() {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.clearCart(userId);
        return Result.success();
    }

    @Operation(summary = "全选/取消全选", description = "需要登录 Token；selected: 1=全选, 0=取消")
    @PutMapping("/selectAll")
    public Result<?> selectAll(@Parameter(description = "1全选 0取消") @RequestParam Integer selected) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.selectAll(userId, selected);
        return Result.success();
    }

    @Operation(summary = "单个选中/取消选中", description = "需要登录 Token")
    @PutMapping("/{cartId}/select")
    public Result<?> selectItem(
            @Parameter(description = "购物车记录ID") @PathVariable Long cartId,
            @Parameter(description = "1选中 0取消") @RequestParam Integer selected) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        cartService.selectItem(userId, cartId, selected);
        return Result.success();
    }
}
