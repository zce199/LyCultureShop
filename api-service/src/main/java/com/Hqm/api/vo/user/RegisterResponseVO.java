package com.Hqm.api.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterResponseVO {
    private Long userId;
    private String email;
    private String username;
    private Integer role;
    private String avatar;

}
