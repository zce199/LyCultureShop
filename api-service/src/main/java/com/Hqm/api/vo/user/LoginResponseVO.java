package com.Hqm.api.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseVO {
    private String token;
    private Long userId;
    private String email;
    private Integer role;
    private String avatar;
}