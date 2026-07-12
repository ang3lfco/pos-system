package com.pos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDto{
    private Long id;
    private String username;
    private String fullName;
    private Boolean active;
    private String roleName;
    private Long roleId;
    private LocalDateTime createdAt;
}
