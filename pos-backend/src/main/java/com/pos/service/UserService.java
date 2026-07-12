package com.pos.service;

import com.pos.model.dto.request.UserRequest;
import com.pos.model.dto.response.RoleResponse;
import com.pos.model.dto.response.UserResponse;

import java.util.List;

public interface UserService{
    List<UserResponse> findAll();
    UserResponse create(UserRequest request);
    UserResponse update(Long id, UserRequest request);
    UserResponse toggleActive(Long id);
    void delete(Long id);
    List<RoleResponse> findAllRoles();
}
