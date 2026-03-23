package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.ResultCode;
import com.mall.dto.OrderCreateDTO;
import com.mall.entity.*;
import com.mall.exception.BusinessException;
import com.mall.mapper.OrderMapper;
import com.mall.service.*;
import com.mall.vo.CartItemVO;
import com.mall.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private OrderItemService orderItemService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, OrderCreateDTO dto) {
        // 获取选中的购物车商品
        List<CartItemVO> cartItems = cartService.getCartList(userId).stream()
                .filter(item -> item.getSelected() == 1)
                .collect(Collectors.toList());
        if (cartItems.isEmpty()) {
            throw new BusinessException(ResultCode.ORDER_CART_EMPTY, "请先选择商品");
        }

        // 验证地址
        Address address = addressService.getAddressById(userId, dto.getAddressId());

        // 计算总金额并扣减库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        String orderNo = generateOrderNo();

        for (CartItemVO item : cartItems) {
            Product product = productService.getById(item.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF, "商品[" + item.getProductName() + "]已下架");
            }
            if (product.getStock() < item.getQuantity()) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH,
                        "商品[" + item.getProductName() + "]库存不足");
            }
            // 扣减库存、增加销量
            product.setStock(product.getStock() - item.getQuantity());
            product.setSales(product.getSales() + item.getQuantity());
            productService.updateById(product);

            BigDecimal subTotal = product.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalPrice(subTotal);
            orderItems.add(orderItem);
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAddressId(dto.getAddressId());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setPayType(dto.getPayType());
        order.setStatus(0);
        order.setRemark(dto.getRemark());
        save(order);

        // 保存订单子项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
        }
        orderItemService.saveBatch(orderItems);

        // 清空已选购物车
        cartItems.forEach(item -> cartService.removeFromCart(userId, item.getId()));

        OrderVO vo = new OrderVO();
        vo.setOrder(order);
        vo.setOrderItems(orderItems);
        vo.setReceiverName(address.getReceiverName());
        vo.setReceiverPhone(address.getReceiverPhone());
        vo.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        return vo;
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        List<OrderItem> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        Address address = addressService.getById(order.getAddressId());

        OrderVO vo = new OrderVO();
        vo.setOrder(order);
        vo.setOrderItems(items);
        if (address != null) {
            vo.setReceiverName(address.getReceiverName());
            vo.setReceiverPhone(address.getReceiverPhone());
            vo.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        }
        return vo;
    }

    @Override
    public IPage<OrderVO> getUserOrderList(Long userId, Page<Order> page, Integer status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        IPage<Order> orderPage = page(page, wrapper);

        // 转换为VO
        IPage<OrderVO> voPage = orderPage.convert(order -> {
            List<OrderItem> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId()));
            OrderVO vo = new OrderVO();
            vo.setOrder(order);
            vo.setOrderItems(items);
            return vo;
        });
        return voPage;
    }

    @Override
    public void cancelOrder(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "只有待付款订单才能取消");
        }
        // 恢复库存
        restoreStock(orderId);
        order.setStatus(4);
        updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "订单状态异常");
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        updateById(order);
    }

    @Override
    public void confirmReceive(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "只有待收货订单才能确认收货");
        }
        order.setStatus(3);
        updateById(order);
    }

    @Override
    public void deleteOrder(Long userId, Long orderId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST, "订单不存在");
        }
        if (order.getStatus() != 3 && order.getStatus() != 4 && order.getStatus() != 6) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR, "只有已完成或已取消的订单才能删除");
        }
        removeById(orderId);
    }

    private void restoreStock(Long orderId) {
        List<OrderItem> items = orderItemService.list(new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product product = productService.getById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSales(Math.max(0, product.getSales() - item.getQuantity()));
                productService.updateById(product);
            }
        }
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        int random = new Random().nextInt(9000) + 1000;
        return timestamp + random;
    }
}
