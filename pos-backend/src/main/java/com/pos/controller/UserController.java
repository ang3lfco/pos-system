package com.pos.controller;

import com.pos.model.dto.request.UserRequest;
import com.pos.model.dto.response.RoleResponse;
import com.pos.model.dto.response.UserResponse;
import com.pos.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController{
    private final UserService userService;

    /** GET /api/users/all - lista todos los usuarios (activos e inactivos) */
    @GetMapping("/all")
    public ResponseEntity<List<UserResponse>> getAll(){
        return ResponseEntity.ok(userService.findAll());
    }

    /** GET /api/users/roles - lista todos los roles disponibles */
    @GetMapping("/roles")
    public ResponseEntity<List<RoleResponse>> getRoles(){
        return ResponseEntity.ok(userService.findAllRoles());
    }

    /** POST /api/users - crear nuevo usuario */
    @PostMapping
    public ResponseEntity<UserResponse> create(@RequestBody UserRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
    }

    /** PUT /api/users/{id} - actualizar usuario */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(@PathVariable Long id, @RequestBody UserRequest request){
        return ResponseEntity.ok(userService.update(id, request));
    }

    /** PATCH /api/users/{id}/toggle-active - activar/desactivar usuario */
    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<UserResponse> toggleActive(@PathVariable Long id){
        return ResponseEntity.ok(userService.toggleActive(id));
    }

    /** DELETE /api/users/{id} - eliminar usuario */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}