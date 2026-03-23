package com.mall.vo;

import com.mall.entity.Category;
import lombok.Data;
import java.util.List;

@Data
public class CategoryVO {

    private Long id;
    private String name;
    private Long parentId;
    private String icon;
    private String image;
    private Integer sort;
    private List<CategoryVO> children;
}
