package com.questionbank.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.entity.Role;

import java.util.List;

public interface RoleService {

    Page<Role> page(Integer pageNum, Integer pageSize, String keyword);

    Role getById(Long id);

    List<Role> list();

    void save(Role role);

    void update(Role role);

    void deleteById(Long id);
}
