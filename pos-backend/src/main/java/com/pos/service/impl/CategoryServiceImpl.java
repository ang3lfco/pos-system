package com.pos.service.impl;

import com.pos.exception.ResourceNotFoundException;
import com.pos.model.dto.request.CategoryRequest;
import com.pos.model.dto.response.CategoryResponse;
import com.pos.model.entity.Category;
import com.pos.repository.CategoryRepository;
import com.pos.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService{
    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> findAll(){
        return categoryRepository.findByActiveTrue()
            .stream().map(this::toResponse).toList();
    }

    @Override
    public List<CategoryResponse> findAllIncludingInactive(){
        return categoryRepository.findAllByOrderByNameAsc()
            .stream().map(this::toResponse).toList();
    }

    @Override
    public CategoryResponse findById(Long id){
        return categoryRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request){
        if(categoryRepository.existsByNameIgnoreCase(request.getName())){
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }
        Category category = Category.builder()
            .name(request.getName().trim())
            .description(request.getDescription())
            .active(request.getActive() != null ? request.getActive() : true)
            .build();
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request){
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));

        categoryRepository.findAllByOrderByNameAsc().stream()
            .filter(c -> !c.getId().equals(id)
                && c.getName().equalsIgnoreCase(request.getName()))
            .findAny()
            .ifPresent(c -> { throw new IllegalArgumentException("Ya existe una categoría con ese nombre"); });

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        if(request.getActive() != null) category.setActive(request.getActive());

        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id){
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));

        long count = categoryRepository.countProductsByCategoryId(id);
        if(count > 0){
            throw new IllegalStateException(
                "No se puede eliminar: la categoría tiene " + count + " producto(s) asociado(s)"
            );
        }
        categoryRepository.delete(category);
    }

    @Override
    @Transactional
    public void toggleActive(Long id){
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
        category.setActive(!category.getActive());
        categoryRepository.save(category);
    }

    private CategoryResponse toResponse(Category c){
        long productCount = categoryRepository.countProductsByCategoryId(c.getId());
        return CategoryResponse.builder()
            .id(c.getId())
            .name(c.getName())
            .description(c.getDescription())
            .active(c.getActive())
            .productCount(productCount)
            .build();
    }
}