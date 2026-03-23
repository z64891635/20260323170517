package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.ResultCode;
import com.mall.dto.CartAddDTO;
import com.mall.entity.Cart;
import com.mall.entity.Product;
import com.mall.exception.BusinessException;
import com.mall.mapper.CartMapper;
import com.mall.service.CartService;
import com.mall.service.ProductService;
import com.mall.vo.CartItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private ProductService productService;

    @Override
    public List<CartItemVO> getCartList(Long userId) {
        return baseMapper.selectCartItemsByUserId(userId);
    }

    @Override
    public void addToCart(Long userId, CartAddDTO dto) {
        Product product = productService.getById(dto.getProductId());
        if (product == null || product.getStatus() == 0) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF, "商品已下架");
        }
        if (product.getStock() < dto.getQuantity()) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH, "库存不足");
        }

        // 若购物车中已有该商品则更新数量
        Cart existing = getOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, dto.getProductId()));
        if (existing != null) {
            int newQty = existing.getQuantity() + dto.getQuantity();
            if (newQty > product.getStock()) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH, "库存不足");
            }
            existing.setQuantity(newQty);
            updateById(existing);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(dto.getProductId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(1);
            save(cart);
        }
    }

    @Override
    public void updateQuantity(Long userId, Long cartId, Integer quantity) {
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车记录不存在");
        }
        cart.setQuantity(quantity);
        updateById(cart);
    }

    @Override
    public void removeFromCart(Long userId, Long cartId) {
        Cart cart = getById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车记录不存在");
        }
        removeById(cartId);
    }

    @Override
    public void clearCart(Long userId) {
        remove(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }

    @Override
    public void selectAll(Long userId, Integer selected) {
        update(new LambdaUpdateWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .set(Cart::getSelected, selected));
    }

    @Override
    public void selectItem(Long userId, Long cartId, Integer selected) {
        update(new LambdaUpdateWrapper<Cart>()
                .eq(Cart::getId, cartId)
                .eq(Cart::getUserId, userId)
                .set(Cart::getSelected, selected));
    }
}
