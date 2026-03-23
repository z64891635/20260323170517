package com.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("mall_review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 订单ID */
    private Long orderId;

    /** 商品ID */
    private Long productId;

    /** 评分 1-5星 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片URL，逗号分隔 */
    private String images;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
