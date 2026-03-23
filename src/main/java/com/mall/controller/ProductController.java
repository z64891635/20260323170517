package com.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.Result;
import com.mall.dto.ProductDTO;
import com.mall.entity.Product;
import com.mall.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;

@Tag(name = "商品管理", description = "商品列表、详情及管理")
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Operation(summary = "商品分页列表")
    @GetMapping("/list")
    public Result<IPage<Product>> list(
            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量，默认10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "最低价格") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "排序方式") @RequestParam(defaultValue = "create_time_desc") String orderBy) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        return Result.success(productService.pageList(page, categoryId, keyword, minPrice, maxPrice, orderBy));
    }

    @Operation(summary = "商品详情")
    @GetMapping("/{id}")
    public Result<Product> detail(@Parameter(description = "商品ID") @PathVariable Long id) {
        return Result.success(productService.getProductDetail(id));
    }

    @Operation(summary = "新增商品（管理员）")
    @PostMapping
    public Result<Product> save(@Valid @RequestBody ProductDTO dto) {
        return Result.success(productService.saveProduct(dto));
    }

    @Operation(summary = "更新商品（管理员）")
    @PutMapping("/{id}")
    public Result<?> update(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Valid @RequestBody ProductDTO dto) {
        productService.updateProduct(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除商品（管理员）")
    @DeleteMapping("/{id}")
    public Result<?> delete(@Parameter(description = "商品ID") @PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }

    @Operation(summary = "更新商品状态（管理员）", description = "status: 1=上架 0=下架")
    @PutMapping("/{id}/status/{status}")
    public Result<?> updateStatus(
            @Parameter(description = "商品ID") @PathVariable Long id,
            @Parameter(description = "状态：1上架，0下架") @PathVariable Integer status) {
        productService.updateStatus(id, status);
        return Result.success();
    }
}
