package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.AddressDTO;
import com.mall.entity.Address;
import com.mall.interceptor.AuthInterceptor;
import com.mall.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Tag(name = "收货地址", description = "用户收货地址管理")
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @Operation(summary = "获取地址列表", description = "需要登录 Token")
    @GetMapping("/list")
    public Result<List<Address>> list() {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(addressService.getAddressList(userId));
    }

    @Operation(summary = "获取地址详情", description = "需要登录 Token")
    @GetMapping("/{addressId}")
    public Result<Address> detail(
            @Parameter(description = "地址ID") @PathVariable Long addressId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(addressService.getAddressById(userId, addressId));
    }

    @Operation(summary = "新增地址", description = "需要登录 Token")
    @PostMapping
    public Result<Address> save(@Valid @RequestBody AddressDTO dto) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(addressService.saveAddress(userId, dto));
    }

    @Operation(summary = "更新地址", description = "需要登录 Token")
    @PutMapping("/{addressId}")
    public Result<?> update(
            @Parameter(description = "地址ID") @PathVariable Long addressId,
            @Valid @RequestBody AddressDTO dto) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        addressService.updateAddress(userId, addressId, dto);
        return Result.success();
    }

    @Operation(summary = "删除地址", description = "需要登录 Token")
    @DeleteMapping("/{addressId}")
    public Result<?> delete(@Parameter(description = "地址ID") @PathVariable Long addressId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        addressService.deleteAddress(userId, addressId);
        return Result.success();
    }

    @Operation(summary = "设为默认地址", description = "需要登录 Token")
    @PutMapping("/{addressId}/default")
    public Result<?> setDefault(@Parameter(description = "地址ID") @PathVariable Long addressId) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        addressService.setDefault(userId, addressId);
        return Result.success();
    }
}
