package com.magicstore.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.magicstore.Response.PageResponse;
import com.magicstore.entity.Product;
import com.magicstore.entity.ProductTypes;
import com.magicstore.repository.ProductRepository;
import com.magicstore.repository.ProductTypeRepository;

@RestController
@RequestMapping("/products")
public class ProductController {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductTypeRepository productTypeRepository;

    // 获取所有商品类型
    @GetMapping("/types")
    public ResponseEntity<?> getAllProductTypes() {
        List<ProductTypes> types = productTypeRepository.findAll();
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", types.stream().map(this::convertToTypeDTO).collect(Collectors.toList()),
                "message", "获取商品类型成功"));
    }

    // 简单分页（上一页/下一页）- 用于首页多分类展示
    @GetMapping("/type/{typeId}/simple")
    public ResponseEntity<?> getProductsByTypeSimplePaging(
            @PathVariable Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        ProductTypes type = productTypeRepository.findById(typeId)
                .orElseThrow(() -> new RuntimeException("商品类型不存在"));

        Page<Product> productPage = productRepository.findByTypeAndStatus(
                type, Product.Status.ACTIVE, PageRequest.of(page, size));

        Map<String, Object> response = new HashMap<>();
        response.put("products", productPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        response.put("hasNext", productPage.hasNext());
        response.put("hasPrevious", productPage.hasPrevious());
        response.put("currentPage", page);

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", response,
                "message", "获取商品列表成功"));
    }

    // 完整分页（带页码）- 用于单分类查看全部
    @GetMapping("/type/{typeId}/full")
    public ResponseEntity<?> getProductsByTypeFullPaging(
            @PathVariable Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        ProductTypes type = productTypeRepository.findById(typeId)
                .orElseThrow(() -> new RuntimeException("商品类型不存在"));

        Page<Product> productPage = productRepository.findByTypeAndStatus(
                type, Product.Status.ACTIVE, PageRequest.of(page, size));

        PageResponse<Map<String, Object>> pageResponse = new PageResponse<>();
        pageResponse.setContent(productPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        pageResponse.setTotalElements(productPage.getTotalElements());
        pageResponse.setTotalPages(productPage.getTotalPages());
        pageResponse.setCurrentPage(productPage.getNumber());
        pageResponse.setPageSize(productPage.getSize());
        pageResponse.setHasNext(productPage.hasNext());
        pageResponse.setHasPrevious(productPage.hasPrevious());

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", pageResponse,
                "message", "获取商品列表成功"));
    }

    // 获取某个类型的所有商品总数
    @GetMapping("/type/{typeId}/count")
    public ResponseEntity<?> getProductCountByType(@PathVariable Long typeId) {
        long count = productRepository.countByTypeIdAndStatus(typeId, Product.Status.ACTIVE);
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", count,
                "message", "获取商品数量成功"));
    }

    // 获取商品详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", convertToDTO(product),
                "message", "获取商品详情成功"));
    }

    // 转换商品为DTO
    private Map<String, Object> convertToDTO(Product product) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", product.getId());
        dto.put("name", product.getName());
        dto.put("description", product.getDescription());
        dto.put("price", product.getPrice());
        dto.put("imageUrl", product.getImageUrl());
        dto.put("status", product.getStatus());
        dto.put("typeId", product.getType().getId());
        dto.put("typeName", product.getType().getName());
        return dto;
    }

    // 转换商品类型为DTO
    private Map<String, Object> convertToTypeDTO(ProductTypes type) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", type.getId());
        dto.put("name", type.getName());
        dto.put("description", type.getDescription());
        return dto;
    }
}