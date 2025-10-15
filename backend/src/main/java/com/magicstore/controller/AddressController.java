package com.magicstore.controller;

import com.magicstore.entity.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.magicstore.entity.Address;
import com.magicstore.repository.AddressRepository;
import com.magicstore.repository.UserRepository;
import com.magicstore.repository.RegionRepository;
import com.magicstore.security.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.magicstore.entity.Region;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private RegionRepository regionRepository;

    @GetMapping("/region/provinces")
    public ResponseEntity<?> getProvinces() {
        try {
            List<Region> provinces = regionRepository.findByParentId(0);
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", provinces,
                    "message", "获取省份数据成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "获取省份数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/region/cities/{provinceId}")
    public ResponseEntity<?> getCities(@PathVariable Integer provinceId) {
        try {
            List<Region> cities = regionRepository.findByParentId(provinceId);
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", cities,
                    "message", "获取城市数据成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "获取城市数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/region/districts/{cityId}")
    public ResponseEntity<?> getDistricts(@PathVariable Integer cityId) {
        try {
            List<Region> districts = regionRepository.findByParentId(cityId);
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", districts,
                    "message", "获取区县数据成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "获取区县数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/region/all")
    public ResponseEntity<?> getAllRegions() {
        try {
            // 获取所有省份
            List<Region> provinces = regionRepository.findByParentId(0);

            // 为每个省份获取城市
            for (Region province : provinces) {
                List<Region> cities = regionRepository.findByParentId(province.getAreaId());

                // 为每个城市获取区县
                for (Region city : cities) {
                    List<Region> districts = regionRepository.findByParentId(city.getAreaId());
                    city.setChildren(districts);
                }
                province.setChildren(cities);
            }

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", provinces,
                    "message", "获取完整地区数据成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "获取完整地区数据失败: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getUserAddresses(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<Address> addresses = addressRepository.findByUser(user);
            return ResponseEntity.ok(addresses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/default")
    public ResponseEntity<?> getDefaultAddress(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Address defaultAddress = addressRepository.findByUserAndIsDefaultTrue(user)
                    .orElse(null);

            return ResponseEntity.ok(defaultAddress);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> addAddress(@RequestHeader("Authorization") String token,
            @Valid @RequestBody AddressRequest request) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Address address = new Address();
            address.setUser(user);
            address.setReceiverName(request.getReceiverName());
            address.setPhoneNumber(request.getPhoneNumber());
            address.setProvince(request.getProvince());
            address.setCity(request.getCity());
            address.setDistrict(request.getDistrict());
            address.setDetailAddress(request.getDetailAddress());
            address.setDefault(request.isDefault());
            address.setAddress(request.getAddress());

            // 如果设置为默认地址，先将其他地址设置为非默认
            if (request.isDefault()) {
                addressRepository.findByUserAndIsDefaultTrue(user)
                        .ifPresent(defaultAddress -> {
                            defaultAddress.setDefault(false);
                            addressRepository.save(defaultAddress);
                        });
            }

            address = addressRepository.save(address);
            return ResponseEntity.ok(Map.of(
                    "message", "地址添加成功",
                    "code", 200,
                    "data", address));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", e.getMessage(),
                    "code", 400));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAddress(@RequestHeader("Authorization") String token,
            @PathVariable Long id, @RequestBody AddressRequest updatedAddress) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Address address = addressRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("地址不存在"));

            if (!address.getUser().getId().equals(user.getId())) {
                return ResponseEntity.badRequest().body("无权操作此地址");
            }
            address.setReceiverName(updatedAddress.getReceiverName());
            address.setPhoneNumber(updatedAddress.getPhoneNumber());
            address.setProvince(updatedAddress.getProvince());
            address.setCity(updatedAddress.getCity());
            address.setDistrict(updatedAddress.getDistrict());
            address.setDetailAddress(updatedAddress.getDetailAddress());
            address.setAddress(updatedAddress.getAddress());
            address.setDefault(updatedAddress.isDefault());

            addressRepository.save(address);

            return ResponseEntity.ok(Map.of(
                    "message", "地址更新成功",
                    "code", 200));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", e.getMessage(),
                    "code", 400));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAddress(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Address address = addressRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("地址不存在"));

            if (!address.getUser().getId().equals(user.getId())) {
                return ResponseEntity.badRequest().body("无权操作此地址");
            }

            addressRepository.delete(address);
            return ResponseEntity.ok(Map.of(
                    "message", "地址删除成功",
                    "code", 200));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", e.getMessage(),
                    "code", 400));
        }
    }

    @PutMapping("/{id}/default")
    public ResponseEntity<?> setDefaultAddress(@RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Address address = addressRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("地址不存在"));

            if (!address.getUser().getId().equals(user.getId())) {
                return ResponseEntity.badRequest().body("无权操作此地址");
            }

            // 将当前默认地址设置为非默认
            addressRepository.findByUserAndIsDefaultTrue(user)
                    .ifPresent(defaultAddress -> {
                        defaultAddress.setDefault(false);
                        addressRepository.save(defaultAddress);
                    });

            // 设置新的默认地址
            address.setDefault(true);
            addressRepository.save(address);

            return ResponseEntity.ok(Map.of(
                    "message", "默认地址设置成功",
                    "code", 200));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", e.getMessage(),
                    "code", 400));
        }
    }

    @Data
    public static class AddressRequest {
        @NotBlank(message = "收货人姓名不能为空")
        private String receiverName;

        @NotBlank(message = "手机号码不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
        private String phoneNumber;

        @NotBlank(message = "省份不能为空")
        private String province;

        @NotBlank(message = "城市不能为空")
        private String city;

        @NotBlank(message = "区县不能为空")
        private String district;

        @NotBlank(message = "详细地址不能为空")
        private String detailAddress;

        @NotBlank(message = "地址整体信息不能为空")
        private String address;

        @JsonProperty("isDefault") //这个注解匹配请求体中的字段名
        private boolean isDefault;

        public boolean isDefault() {
            return isDefault;
        }
    }
}