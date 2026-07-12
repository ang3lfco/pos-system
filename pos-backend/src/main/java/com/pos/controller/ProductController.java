package com.pos.controller;

import com.pos.model.dto.request.ProductRequest;
import com.pos.model.dto.response.ProductResponse;
import com.pos.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController{
    private final ProductService productService;

    /** GET /api/products -> todos los productos activos */
    @GetMapping
    public ResponseEntity<List<ProductResponse>> findAll(){
        return ResponseEntity.ok(productService.findAll());
    }

    /** GET /api/products/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(productService.findById(id));
    }

    /** GET /api/products?categoryId=1 */
    @GetMapping(params = "categoryId")
    public ResponseEntity<List<ProductResponse>> findByCategory(@RequestParam Long categoryId){
        return ResponseEntity.ok(productService.findByCategory(categoryId));
    }

    /** GET /api/products/search?q=cafe */
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> search(@RequestParam String q){
        return ResponseEntity.ok(productService.search(q));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ProductResponse>> findAllIncludingInactive(){
        return ResponseEntity.ok(productService.findAllIncludingInactive());
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest request){
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id){
        productService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}