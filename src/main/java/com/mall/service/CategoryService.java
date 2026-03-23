package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.entity.Category;
import com.mall.vo.CategoryVO;
import java.util.List;

public interface CategoryService extends IService<Category> {

    List<CategoryVO> getTree();

    List<Category> listByParentId(Long parentId);

    Category saveCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Long id);
}
