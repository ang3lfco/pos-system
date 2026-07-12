package com.pos.model.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest{
    private String username;
    private String password;
    private String fullName;
    private Long roleId;
    private Boolean active;
}