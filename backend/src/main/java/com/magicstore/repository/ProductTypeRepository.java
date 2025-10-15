package com.magicstore.repository;

import com.magicstore.entity.ProductTypes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductTypeRepository extends JpaRepository<ProductTypes, Long> {
    ProductTypes findByName(String name);
}