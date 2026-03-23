package com.mall.vo;

import com.mall.entity.Order;
import com.mall.entity.OrderItem;
import lombok.Data;
import java.util.List;

@Data
public class OrderVO {

    private Order order;
    private List<OrderItem> orderItems;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
}
