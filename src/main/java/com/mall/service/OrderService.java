package com.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.OrderCreateDTO;
import com.mall.entity.Order;
import com.mall.vo.OrderVO;

public interface OrderService extends IService<Order> {

    OrderVO createOrder(Long userId, OrderCreateDTO dto);

    OrderVO getOrderDetail(Long userId, Long orderId);

    IPage<OrderVO> getUserOrderList(Long userId, Page<Order> page, Integer status);

    void cancelOrder(Long userId, Long orderId);

    void payOrder(Long userId, Long orderId);

    void confirmReceive(Long userId, Long orderId);

    void deleteOrder(Long userId, Long orderId);
}
