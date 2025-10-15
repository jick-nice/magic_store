package com.magicstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.SecondHandProductType;

@Repository
public interface SecondHandProductTypeRepository extends JpaRepository<SecondHandProductType, Long> {
}