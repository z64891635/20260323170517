package com.mall.dto;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class ReviewAddDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低1星")
    @Max(value = 5, message = "评分最高5星")
    private Integer rating;

    @NotBlank(message = "评价内容不能为空")
    @Size(min = 1, max = 500, message = "评价内容长度1-500字")
    private String content;

    /** 评价图片URL，逗号分隔（可选） */
    private String images;
}
