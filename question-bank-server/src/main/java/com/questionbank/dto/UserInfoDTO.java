package com.questionbank.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserInfoDTO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private List<String> roles;
    private String token;
}
