package com.questionbank.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionbank.common.BusinessException;
import com.questionbank.common.ResultCode;
import com.questionbank.dto.LoginDTO;
import com.questionbank.dto.UserDTO;
import com.questionbank.dto.UserInfoDTO;
import com.questionbank.entity.Role;
import com.questionbank.entity.User;
import com.questionbank.entity.UserRole;
import com.questionbank.mapper.RoleMapper;
import com.questionbank.mapper.UserMapper;
import com.questionbank.mapper.UserRoleMapper;
import com.questionbank.service.UserService;
import com.questionbank.util.JwtTokenUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserInfoDTO login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = (User) authentication.getPrincipal();
        
        UserInfoDTO userInfo = new UserInfoDTO();
        BeanUtils.copyProperties(user, userInfo);
        
        List<String> roleCodes = new ArrayList<>();
        if (user.getRoleCodes() != null && !user.getRoleCodes().isEmpty()) {
            roleCodes = user.getRoleCodes();
        }
        userInfo.setRoles(roleCodes);
        
        String token = jwtTokenUtil.generateToken(user.getUsername());
        userInfo.setToken(token);
        
        return userInfo;
    }

    @Override
    public UserInfoDTO getUserInfo(String username) {
        User user = userMapper.selectByUsernameWithRoles(username);
        
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        UserInfoDTO userInfo = new UserInfoDTO();
        BeanUtils.copyProperties(user, userInfo);
        
        List<String> roleCodes = new ArrayList<>();
        if (user.getRoleCodes() != null && !user.getRoleCodes().isEmpty()) {
            roleCodes = user.getRoleCodes();
        }
        userInfo.setRoles(roleCodes);
        
        return userInfo;
    }

    @Override
    public Page<User> page(Integer pageNum, Integer pageSize, String keyword) {
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or().like(User::getNickname, keyword)
                   .or().like(User::getEmail, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        
        List<User> records = userMapper.selectUserWithRoles(wrapper);
        page.setRecords(records);
        
        LambdaQueryWrapper<User> countWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            countWrapper.like(User::getUsername, keyword)
                       .or().like(User::getNickname, keyword)
                       .or().like(User::getEmail, keyword);
        }
        Long total = userMapper.selectCount(countWrapper);
        page.setTotal(total != null ? total : 0L);
        
        return page;
    }

    @Override
    public User getById(Long id) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getId, id);
        List<User> users = userMapper.selectUserWithRoles(wrapper);
        if (users == null || users.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        return users.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(UserDTO userDTO) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, userDTO.getUsername());
        Long count = userMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setPassword(passwordEncoder.encode(userDTO.getUsername()));
        user.setStatus(1);
        userMapper.insert(user);
        
        if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
            for (Long roleId : userDTO.getRoleIds()) {
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserDTO userDTO) {
        User existingUser = userMapper.selectById(userDTO.getId());
        if (existingUser == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, userDTO.getUsername())
               .ne(User::getId, userDTO.getId());
        Long count = userMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        userMapper.updateById(user);
        
        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userDTO.getId());
        userRoleMapper.delete(deleteWrapper);
        
        if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
            for (Long roleId : userDTO.getRoleIds()) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userDTO.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        userMapper.deleteById(id);
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getUserId, id);
        userRoleMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        userMapper.deleteBatchIds(ids);
        
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(UserRole::getUserId, ids);
        userRoleMapper.delete(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }
}
