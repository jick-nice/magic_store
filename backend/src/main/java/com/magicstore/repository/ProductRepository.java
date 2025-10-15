package com.magicstore.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.Product;
import com.magicstore.entity.ProductTypes;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByTypeAndStatus(ProductTypes type, Product.Status status, Pageable pageable);
    
    Page<Product> findByStatus(Product.Status status, Pageable pageable);
    
    @Query("SELECT COUNT(p) FROM Product p WHERE p.type.id = :typeId AND p.status = :status")
    long countByTypeIdAndStatus(@Param("typeId") Long typeId, @Param("status") Product.Status status);
    
    @Query("SELECT p FROM Product p WHERE p.type.id = :typeId AND p.status = 'ACTIVE'")
    List<Product> findActiveProductsByTypeId(@Param("typeId") Long typeId);
    
    Page<Product> findByNameContainingAndStatus(String name, Product.Status status, Pageable pageable);
}