package com.mall.service;

import com.mall.dto.UserLoginDTO;
import com.mall.dto.UserRegisterDTO;
import com.mall.entity.User;
import com.mall.vo.UserVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {

    UserVO register(UserRegisterDTO dto);

    UserVO login(UserLoginDTO dto);

    User getUserById(Long userId);

    void updateUser(Long userId, User user);

    void updatePassword(Long userId, String oldPassword, String newPassword);
}
