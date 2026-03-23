package com.mall.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class OrderCreateDTO {

    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    /** 支付方式 1:微信 2:支付宝 3:银行卡 */
    private Integer payType = 1;

    private String remark;
}
