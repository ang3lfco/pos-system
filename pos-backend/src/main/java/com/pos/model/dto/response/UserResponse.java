package com.pos.model.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse{
    private Long id;
    private String username;
    private String fullName;
    private Boolean active;
    private Long roleId;
    private String roleName;
    private LocalDateTime createdAt;
}