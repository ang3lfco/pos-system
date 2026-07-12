package com.pos.controller;

import com.pos.model.dto.request.CategoryRequest;
import com.pos.model.dto.response.CategoryResponse;
import com.pos.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController{
    private final CategoryService categoryService;

    /** GET /api/categories -> solo activas */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll(){
        return ResponseEntity.ok(categoryService.findAll());
    }

    /** GET /api/categories/all -> incluye inactivas */
    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponse>> findAllIncludingInactive(){
        return ResponseEntity.ok(categoryService.findAllIncludingInactive());
    }

    /** GET /api/categories/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(categoryService.findById(id));
    }

    /** POST /api/categories */
    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    /** PUT /api/categories/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request){
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    /** DELETE /api/categories/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** PATCH /api/categories/{id}/toggle-active */
    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id){
        categoryService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}