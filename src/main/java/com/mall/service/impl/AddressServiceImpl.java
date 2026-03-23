package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dto.AddressDTO;
import com.mall.entity.Address;
import com.mall.exception.BusinessException;
import com.mall.mapper.AddressMapper;
import com.mall.service.AddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Override
    public List<Address> getAddressList(Long userId) {
        return list(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime));
    }

    @Override
    public Address getAddressById(Long userId, Long addressId) {
        Address address = getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Address saveAddress(Long userId, AddressDTO dto) {
        Address address = new Address();
        BeanUtils.copyProperties(dto, address);
        address.setUserId(userId);
        if (dto.getIsDefault() == 1) {
            // 取消其他默认地址
            cancelOtherDefault(userId, null);
        }
        save(address);
        return address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Long addressId, AddressDTO dto) {
        Address address = getAddressById(userId, addressId);
        BeanUtils.copyProperties(dto, address);
        if (dto.getIsDefault() == 1) {
            cancelOtherDefault(userId, addressId);
        }
        updateById(address);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        Address address = getAddressById(userId, addressId);
        removeById(addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long addressId) {
        getAddressById(userId, addressId);
        cancelOtherDefault(userId, null);
        update(new LambdaUpdateWrapper<Address>()
                .eq(Address::getId, addressId)
                .set(Address::getIsDefault, 1));
    }

    private void cancelOtherDefault(Long userId, Long excludeId) {
        LambdaUpdateWrapper<Address> wrapper = new LambdaUpdateWrapper<Address>()
                .eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 0);
        if (excludeId != null) {
            wrapper.ne(Address::getId, excludeId);
        }
        update(wrapper);
    }
}
