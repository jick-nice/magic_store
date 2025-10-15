package com.magicstore.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.magicstore.entity.SecondHandProduct;
import com.magicstore.entity.SecondHandProductType;
import com.magicstore.entity.User;
import com.magicstore.repository.SecondHandProductRepository;
import com.magicstore.repository.SecondHandProductTypeRepository;
import com.magicstore.repository.UserRepository;
import com.magicstore.security.JwtTokenProvider;

@RestController
@RequestMapping("/second-hand-products")
public class SecondHandProductController {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandProductController.class);

    @Autowired
    private SecondHandProductRepository repository;

    @Autowired
    private SecondHandProductTypeRepository typeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtUtils;

    @GetMapping("/types")
    public ResponseEntity<?> getProductTypes() {
        List<SecondHandProductType> types = typeRepository.findAll();
        return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", types,
                "message", "获取闲置商品类型成功"));
    }

    // 简单分页接口
    @GetMapping("/type/{typeId}/simple")
    public ResponseEntity<?> getSimpleProductsByType(
            @PathVariable Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {

        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<SecondHandProduct> productPage = repository.findByTypeIdAndStatus(
                typeId, 
                SecondHandProduct.Status.ACTIVE,
                pageable);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of(
                            "products", productPage.getContent(),
                            "hasNext", productPage.hasNext(),
                            "hasPrevious", productPage.hasPrevious()),
                    "message", "获取闲置商品列表成功"));
        } catch (Exception e) {
            logger.error("获取商品列表失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()));
        }
    }

    // 完整分页接口
    @GetMapping("/type/{typeId}/full")
    public ResponseEntity<?> getFullProductsByType(
            @PathVariable Long typeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String condition) {

        try {
            // 参数验证
            if (page < 0) {
                page = 0;
            }
            if (size <= 0) {
                size = 24;
            }

            // 创建排序对象
            Sort sorting = Sort.unsorted();
            if (sort != null && !sort.isEmpty()) {
                String[] sortParams = sort.split(",");
                if (sortParams.length == 2 && sortParams[0].equals("price")) {
                    Sort.Direction direction = sortParams[1].equalsIgnoreCase("desc") ? 
                        Sort.Direction.DESC : Sort.Direction.ASC;
                    sorting = Sort.by(direction, "price");
                }
            }

            // 创建分页对象
            Pageable pageable = PageRequest.of(page, size, sorting);
            Page<SecondHandProduct> productPage;

            // 根据条件筛选
            if (condition != null && !condition.isEmpty()) {
                try {
                    SecondHandProduct.Condition conditionEnum = SecondHandProduct.Condition.valueOf(condition.toUpperCase());
                    productPage = repository.findByTypeIdAndStatusAndCondition(
                        typeId,
                        SecondHandProduct.Status.ACTIVE,
                        conditionEnum,
                        pageable);
                } catch (IllegalArgumentException e) {
                    logger.error("Invalid condition value: " + condition);
                    return ResponseEntity.ok(Map.of(
                        "code", 400,
                        "message", "无效的商品成色条件"));
                }
            } else {
                productPage = repository.findByTypeIdAndStatus(
                    typeId,
                    SecondHandProduct.Status.ACTIVE,
                    pageable);
            }

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of(
                            "content", productPage.getContent(),
                            "totalPages", productPage.getTotalPages(),
                            "totalElements", productPage.getTotalElements(),
                            "currentPage", page,
                            "hasNext", productPage.hasNext(),
                            "hasPrevious", productPage.hasPrevious()),
                    "message", "获取闲置商品列表成功"));
        } catch (Exception e) {
            logger.error("获取商品列表失败", e);
            return ResponseEntity.ok(Map.of(
                    "code", 400,
                    "message", "获取商品列表失败：" + e.getMessage()));
        }
    }

    // 辅助方法：创建分页和排序对象
    private Pageable createPageable(int page, int size, String sort) {
        if (sort != null) {
            String[] sortParams = sort.split(",");
            String property = sortParams[0];
            Sort.Direction direction = sortParams.length > 1 &&
                    sortParams[1].equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            return PageRequest.of(page, size, Sort.by(direction, property));
        }
        return PageRequest.of(page, size);
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody SecondHandProduct product) {
        try {
            // 设置创建时间和状态
            product.setStatus(SecondHandProduct.Status.ACTIVE);
            SecondHandProduct savedProduct = repository.save(product);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", savedProduct,
                    "message", "商品发布成功"));
        } catch (Exception e) {
            logger.error("商品发布失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "商品发布失败: " + e.getMessage()));
        }
    }

    @GetMapping("/my-products")
    public ResponseEntity<?> getMyProducts(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            String email = jwtUtils.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Pageable pageable = PageRequest.of(page, size);
            Page<SecondHandProduct> productPage = repository.findByUserId(user.getId(), pageable);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of(
                            "content", productPage.getContent(),
                            "totalElements", productPage.getTotalElements(),
                            "totalPages", productPage.getTotalPages(),
                            "currentPage", productPage.getNumber(),
                            "size", productPage.getSize()),
                    "message", "获取成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleProductStatus(@PathVariable Long id) {
        try {
            SecondHandProduct product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("商品不存在"));

            // 切换状态
            if (product.getStatus() == SecondHandProduct.Status.ACTIVE) {
                product.setStatus(SecondHandProduct.Status.DISCONTINUED);
            } else if (product.getStatus() == SecondHandProduct.Status.DISCONTINUED) {
                product.setStatus(SecondHandProduct.Status.ACTIVE);
            } else if (product.getStatus() == SecondHandProduct.Status.SOLD) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "该商品已售出，无法更改状态"
                ));
            }

            product.setUpdatedAt(LocalDateTime.now());
            repository.save(product);

            return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "商品状态已更新",
                "data", product
            ));
        } catch (Exception e) {
            logger.error("更新商品状态失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                "code", 400,
                "message", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtils.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            SecondHandProduct product = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            if (!product.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("无权删除此商品");
            }

            repository.delete(product);

            return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "删除成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "code", 400,
                "message", e.getMessage()
            ));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody SecondHandProduct updatedProduct,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtils.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            SecondHandProduct product = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("商品不存在"));

            if (!product.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("无权修改此商品");
            }

            // 更新商品信息，保留原有的用户ID和创建时间
            updatedProduct.setId(id);
            updatedProduct.setUser(product.getUser());
            repository.save(updatedProduct);

            return ResponseEntity.ok(Map.of(
                "code", 200,
                "data", updatedProduct,
                "message", "更新成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "code", 400,
                "message", e.getMessage()
            ));
        }
    }
}