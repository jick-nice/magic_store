package com.magicstore.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/second-hand-products")
public class SecondHandProductController {

    @GetMapping("/type/{type}/simple")
    public ResponseEntity<?> getSimpleProductsByType(
        @PathVariable Long type,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "8") int size) {
        // ...保持原有逻辑不变...
        return ResponseEntity.ok(Map.of(
            "message", "获取闲置商品列表成功",
            "data", products
        ));
    }
} 