package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.entity.Category;
import com.mall.mapper.CategoryMapper;
import com.mall.service.CategoryService;
import com.mall.vo.CategoryVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<CategoryVO> getTree() {
        List<Category> allCategories = list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));

        // 转换为VO
        List<CategoryVO> voList = allCategories.stream().map(c -> {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());

        // 构建树形结构
        Map<Long, List<CategoryVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(CategoryVO::getParentId));

        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO vo : voList) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                vo.setChildren(parentMap.getOrDefault(vo.getId(), new ArrayList<>()));
                roots.add(vo);
            }
        }
        return roots;
    }

    @Override
    public List<Category> listByParentId(Long parentId) {
        return list(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, parentId)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));
    }

    @Override
    public Category saveCategory(Category category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        save(category);
        return category;
    }

    @Override
    public void updateCategory(Category category) {
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        removeById(id);
    }
}
