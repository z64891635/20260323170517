package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.CartAddDTO;
import com.mall.entity.Cart;
import com.mall.vo.CartItemVO;
import java.util.List;

public interface CartService extends IService<Cart> {

    List<CartItemVO> getCartList(Long userId);

    void addToCart(Long userId, CartAddDTO dto);

    void updateQuantity(Long userId, Long cartId, Integer quantity);

    void removeFromCart(Long userId, Long cartId);

    void clearCart(Long userId);

    void selectAll(Long userId, Integer selected);

    void selectItem(Long userId, Long cartId, Integer selected);
}
