package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.dto.LoginDTO;
import com.questionbank.dto.UserDTO;
import com.questionbank.dto.UserInfoDTO;
import com.questionbank.entity.User;

import java.util.List;

public interface UserService {

    UserInfoDTO login(LoginDTO loginDTO);

    UserInfoDTO getUserInfo(String username);

    Page<User> page(Integer pageNum, Integer pageSize, String keyword);

    User getById(Long id);

    void save(UserDTO userDTO);

    void update(UserDTO userDTO);

    void deleteById(Long id);

    void deleteBatch(List<Long> ids);

    void resetPassword(Long id, String newPassword);

    void updateStatus(Long id, Integer status);
}
