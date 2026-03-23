package com.mall.controller;

import com.mall.common.Result;
import com.mall.entity.Category;
import com.mall.service.CategoryService;
import com.mall.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商品分类", description = "分类树查询及管理")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Operation(summary = "获取分类树")
    @GetMapping("/tree")
    public Result<List<CategoryVO>> getTree() {
        return Result.success(categoryService.getTree());
    }

    @Operation(summary = "获取子分类列表")
    @GetMapping("/children/{parentId}")
    public Result<List<Category>> getChildren(
            @Parameter(description = "父分类ID") @PathVariable Long parentId) {
        return Result.success(categoryService.listByParentId(parentId));
    }

    @Operation(summary = "新增分类（管理员）")
    @PostMapping
    public Result<Category> save(@RequestBody Category category) {
        return Result.success(categoryService.saveCategory(category));
    }

    @Operation(summary = "更新分类（管理员）")
    @PutMapping("/{id}")
    public Result<?> update(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @RequestBody Category category) {
        category.setId(id);
        categoryService.updateCategory(category);
        return Result.success();
    }

    @Operation(summary = "删除分类（管理员）")
    @DeleteMapping("/{id}")
    public Result<?> delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }
}
