package com.pos.client.dto;

import lombok.Data;

@Data
public class UserRequestDto{
    private String username;
    private String password;
    private String fullName;
    private Long roleId;
    private Boolean active;
}