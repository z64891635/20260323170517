package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.AddressDTO;
import com.mall.entity.Address;
import java.util.List;

public interface AddressService extends IService<Address> {

    List<Address> getAddressList(Long userId);

    Address getAddressById(Long userId, Long addressId);

    Address saveAddress(Long userId, AddressDTO dto);

    void updateAddress(Long userId, Long addressId, AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefault(Long userId, Long addressId);
}
