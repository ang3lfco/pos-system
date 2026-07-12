package com.pos.repository;

import com.pos.model.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>{
    List<Product> findByActiveTrueOrderByNameAsc();
    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);

    @Query
    ("SELECT p FROM Product p WHERE p.active = true AND " +
        "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
        " LOWER(p.sku)  LIKE LOWER(CONCAT('%', :query, '%')))")
    
    List<Product> search(String query);
    List<Product> findAllByOrderByNameAsc();
}