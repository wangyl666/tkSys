package com.questionbank.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Data
@TableName("user")
public class User implements UserDetails {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String nickname;
    
    private String email;
    
    private String phone;
    
    private String avatar;
    
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer isDeleted;
    
    @TableField(exist = false)
    private List<Role> roles = new ArrayList<>();
    
    @Getter(AccessLevel.NONE)
    @TableField(exist = false)
    private String roleCodes;
    
    @TableField(exist = false)
    private String roleNames;
    
    @TableField(exist = false)
    private String roleIds;

    public List<String> getRoleCodes() {
        if (this.roleCodes != null && !this.roleCodes.isEmpty()) {
            return Arrays.asList(this.roleCodes.split(","));
        }
        return new ArrayList<>();
    }
    
    public List<Long> getRoleIdList() {
        if (this.roleIds != null && !this.roleIds.isEmpty()) {
            return Arrays.stream(this.roleIds.split(","))
                         .map(Long::parseLong)
                         .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return getRoleCodes().stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
