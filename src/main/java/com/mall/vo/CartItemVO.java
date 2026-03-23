package com.mall.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemVO {

    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private Integer selected;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer stock;

    /** 小计 */
    public BigDecimal getSubtotal() {
        if (price != null && quantity != null) {
            return price.multiply(new BigDecimal(quantity));
        }
        return BigDecimal.ZERO;
    }
}
