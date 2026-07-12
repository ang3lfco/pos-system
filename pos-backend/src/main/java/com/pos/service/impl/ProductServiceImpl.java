package com.pos.service.impl;

import com.pos.exception.ResourceNotFoundException;
import com.pos.model.dto.request.ProductRequest;
import com.pos.model.dto.response.ProductResponse;
import com.pos.model.entity.Category;
import com.pos.model.entity.Product;
import com.pos.repository.CategoryRepository;
import com.pos.repository.ProductRepository;
import com.pos.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<ProductResponse> findAll(){
        return productRepository.findByActiveTrueOrderByNameAsc()
            .stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProductResponse> findAllIncludingInactive(){
        return productRepository.findAllByOrderByNameAsc()
            .stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProductResponse> findByCategory(Long categoryId){
        return productRepository.findByCategoryIdAndActiveTrue(categoryId)
            .stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProductResponse> search(String query){
        return productRepository.search(query)
            .stream().map(this::toResponse).toList();
    }

    @Override
    public ProductResponse findById(Long id){
        return productRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request){
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        Product product = Product.builder()
            .sku(request.getSku())
            .name(request.getName())
            .description(request.getDescription())
            .price(request.getPrice())
            .cost(request.getCost() != null ? request.getCost() : java.math.BigDecimal.ZERO)
            .stock(request.getStock())
            .trackStock(request.getTrackStock())
            .category(category)
            .active(request.getActive() != null ? request.getActive() : true)
            .build();

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request){
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCost(request.getCost() != null ? request.getCost() : java.math.BigDecimal.ZERO);
        product.setStock(request.getStock());
        product.setTrackStock(request.getTrackStock());
        product.setCategory(category);
        product.setActive(request.getActive() != null ? request.getActive() : true);

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id){
        if(!productRepository.existsById(id)){
            throw new ResourceNotFoundException("Producto no encontrado: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void toggleActive(Long id){
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
        product.setActive(!product.getActive());
        productRepository.save(product);
    }

    private ProductResponse toResponse(Product p){
        return ProductResponse.builder()
            .id(p.getId())
            .sku(p.getSku())
            .name(p.getName())
            .description(p.getDescription())
            .price(p.getPrice())
            .stock(p.getStock())
            .trackStock(p.getTrackStock())
            .categoryId(p.getCategory().getId())
            .categoryName(p.getCategory().getName())
            .active(p.getActive())
            .build();
    }
}