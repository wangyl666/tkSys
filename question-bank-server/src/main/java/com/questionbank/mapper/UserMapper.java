package com.questionbank.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.questionbank.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT u.*, GROUP_CONCAT(r.id) as role_ids, GROUP_CONCAT(r.code) as role_codes, GROUP_CONCAT(r.name) as role_names " +
            "FROM (SELECT * FROM user ${ew.customSqlSegment}) u " +
            "LEFT JOIN user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN role r ON ur.role_id = r.id AND r.is_deleted = 0 " +
            "GROUP BY u.id ORDER BY u.create_time DESC")
    List<User> selectUserWithRoles(@Param(Constants.WRAPPER) Wrapper<User> queryWrapper);

    @Select("SELECT u.*, GROUP_CONCAT(r.id) as role_ids, GROUP_CONCAT(r.code) as role_codes, GROUP_CONCAT(r.name) as role_names " +
            "FROM user u " +
            "LEFT JOIN user_role ur ON u.id = ur.user_id " +
            "LEFT JOIN role r ON ur.role_id = r.id " +
            "WHERE u.username = #{username} " +
            "GROUP BY u.id")
    User selectByUsernameWithRoles(@Param("username") String username);
}
