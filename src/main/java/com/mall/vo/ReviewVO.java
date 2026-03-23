package com.mall.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewVO {

    private Long id;

    /** 评价用户ID */
    private Long userId;

    /** 用户昵称 */
    private String nickname;

    /** 用户头像 */
    private String avatar;

    /** 商品ID */
    private Long productId;

    /** 商品名称（我的评价列表使用） */
    private String productName;

    /** 商品主图（我的评价列表使用） */
    private String productImage;

    /** 评分 1-5 */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 评价图片URL，逗号分隔 */
    private String images;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
