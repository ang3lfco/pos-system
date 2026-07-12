package com.pos.service.impl;

import com.pos.exception.ResourceNotFoundException;
import com.pos.model.dto.request.UserRequest;
import com.pos.model.dto.response.RoleResponse;
import com.pos.model.dto.response.UserResponse;
import com.pos.model.entity.Role;
import com.pos.model.entity.User;
import com.pos.repository.RoleRepository;
import com.pos.repository.UserRepository;
import com.pos.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponse> findAll(){
        return userRepository.findAll()
            .stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException(
                "El usuario '" + request.getUsername() + "' ya existe"
            );
        }

        Role role = roleRepository.findById(request.getRoleId()).orElseThrow(() -> 
            new ResourceNotFoundException("Rol no encontrado: " + request.getRoleId())
        );

        User user = User.builder()
            .username(request.getUsername())
            .fullName(request.getFullName())
            .password(passwordEncoder.encode(request.getPassword()))
            .active(request.getActive() != null ? request.getActive() : true)
            .role(role)
            .build();

        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest request){
        User user = userRepository.findById(id).orElseThrow(() -> 
            new ResourceNotFoundException("Usuario no encontrado: " + id)
        );

        if(!user.getUsername().equals(request.getUsername())){
            if(userRepository.existsByUsername(request.getUsername())){
                throw new IllegalArgumentException(
                    "El usuario '" + request.getUsername() + "' ya existe"
                );
            }
            user.setUsername(request.getUsername());
        }

        user.setFullName(request.getFullName());

        if(request.getPassword() != null && !request.getPassword().isBlank()){
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if(request.getActive() != null){
            user.setActive(request.getActive());
        }

        if(request.getRoleId() != null){
            Role role = roleRepository.findById(request.getRoleId()).orElseThrow(() -> 
                new ResourceNotFoundException("Rol no encontrado: " + request.getRoleId())
            );
            user.setRole(role);
        }

        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse toggleActive(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> 
            new ResourceNotFoundException("Usuario no encontrado: " + id)
        );
        user.setActive(!Boolean.TRUE.equals(user.getActive()));
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void delete(Long id){
        if(!userRepository.existsById(id)){
            throw new ResourceNotFoundException("Usuario no encontrado: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    public List<RoleResponse> findAllRoles(){
        return roleRepository.findAll()
            .stream()
            .map(r -> RoleResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .build()
            ).collect(Collectors.toList());
    }

    // mapper
    private UserResponse toResponse(User u){
        return UserResponse.builder()
            .id(u.getId())
            .username(u.getUsername())
            .fullName(u.getFullName())
            .active(u.getActive())
            .roleId(u.getRole() != null ? u.getRole().getId() : null)
            .roleName(u.getRole() != null ? u.getRole().getName() : null)
            .createdAt(u.getCreatedAt())
            .build();
    }
}