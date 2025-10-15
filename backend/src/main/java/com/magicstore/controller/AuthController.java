package com.magicstore.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.magicstore.entity.Business;
import com.magicstore.entity.Mission;
import com.magicstore.entity.MissionImage;
import com.magicstore.entity.Product;
import com.magicstore.entity.SecondHandProduct;
import com.magicstore.entity.SecondHandProductType;
import com.magicstore.entity.User;
import com.magicstore.entity.UserRole;
import com.magicstore.entity.VerificationCode;
import com.magicstore.repository.BusinessRepository;
import com.magicstore.repository.MissionRepository;
import com.magicstore.repository.ProductRepository;
import com.magicstore.repository.SecondHandProductRepository;
import com.magicstore.repository.SecondHandProductTypeRepository;
import com.magicstore.repository.UserRepository;
import com.magicstore.repository.VerificationCodeRepository;
import com.magicstore.security.JwtTokenProvider;
import com.magicstore.service.EmailService;
import com.magicstore.service.FileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/auth") 
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtTokenProvider jwtUtils;

    @Autowired
    private BusinessRepository businessRepository;

    @Autowired
    private FileService fileService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecondHandProductRepository secondHandProductRepository;

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private SecondHandProductTypeRepository secondHandProductTypeRepository;

    @PostMapping("/send-code")
    public ResponseEntity<?> sendVerificationCode(@Valid @RequestBody EmailRequest request) {
        System.out.println("\u001B[36m收到发送验证码请求，邮箱: " + request.getEmail() + "\u001B[0m");
        try {
            // 验证邮箱格式
            if (!isValidEmail(request.getEmail())) {
                logger.warn("邮箱格式无效: {}", request.getEmail());
                return ResponseEntity.status(400).body(Map.of(
                        "message", "请输入有效的邮箱地址",
                        "code", "INVALID_EMAIL"));
            }

            // 清理过期的验证码
            verificationCodeRepository.deleteByEmailAndExpiryDateBefore(request.getEmail(), LocalDateTime.now());

            // 检查是否存在未过期的验证码
            Optional<VerificationCode> existingCode = verificationCodeRepository
                    .findByEmailAndUsedFalse(request.getEmail());

            if (existingCode.isPresent()) {
                VerificationCode code = existingCode.get();
                if (!code.isExpired()) {
                    // 如果验证码未过期，返回提示信息
                    return ResponseEntity.status(400).body(Map.of(
                            "message", "验证码未使用，请稍后重试",
                            "code", "CODE_NOT_EXPIRED"));
                } else {
                    // 如果验证码已过期，删除它
                    verificationCodeRepository.delete(code);
                }
            }

            // 生成新的验证码
            String code = generateVerificationCode();
            System.out.println("\u001B[33m生成的验证码: " + code + "\u001B[0m");
            VerificationCode verificationCode = new VerificationCode();
            verificationCode.setEmail(request.getEmail());
            verificationCode.setCode(code);
            verificationCode.setExpiryDate(LocalDateTime.now().plusMinutes(5));
            verificationCode.setUsed(false);

            try {
                verificationCodeRepository.save(verificationCode);
                // 异步发送邮件
                emailService.sendVerificationCode(request.getEmail(), code);
                System.out.println("\u001B[32m验证码发送成功\u001B[0m");
                return ResponseEntity.ok(Map.of(
                        "message", "验证码已发送到您的邮箱",
                        "code", "SUCCESS"));
            } catch (MailException e) { // 专门处理邮件发送异常
                logger.error("邮件发送失败: {}", e.getMessage(), e);
                return ResponseEntity.status(503).body(Map.of(
                        "message", "邮件发送失败，请检查邮箱地址是否正确",
                        "code", "MAIL_SEND_ERROR"));
            } catch (DataAccessException e) { // 处理数据库异常
                logger.error("数据库操作失败: {}", e.getMessage(), e);
                return ResponseEntity.status(500).body(Map.of(
                        "message", "系统错误，请稍后重试",
                        "code", "DATABASE_ERROR"));
            } catch (Exception e) { // 处理其他异常
                logger.error("发送验证码时发生未预期的错误: {}", e.getMessage(), e);
                return ResponseEntity.status(500).body(Map.of(
                        "message", "系统错误，请稍后重试",
                        "code", "UNKNOWN_ERROR"));
            }
        } catch (Exception e) {
            logger.error("发送验证码过程中发生未预期的错误: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of(
                    "message", "系统错误，请稍后重试",
                    "code", "UNKNOWN_ERROR"));
        }
    }

    private String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // 简单的邮箱格式验证
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    @Data
    public static class EmailRequest {
        @NotBlank
        @Email
        private String email;
    }

    @PostMapping("/login")
    @Transactional
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        System.out.println("\u001B[36m收到登录请求，邮箱: " + loginRequest.getEmail() + "\u001B[0m");
        try {
            // 1. 验证码检查
            Optional<VerificationCode> verificationCodeOpt = verificationCodeRepository
                    .findByEmailAndCodeAndUsedFalse(loginRequest.getEmail(), loginRequest.getCode());

            if (verificationCodeOpt.isEmpty()) {
                System.out.println("\u001B[31m验证码无效或已使用\u001B[0m");
                return ResponseEntity.badRequest().body(Map.of("message", "验证码无效或已使用"));
            }

            VerificationCode verificationCode = verificationCodeOpt.get();
            if (verificationCode.isExpired()) {
                System.out.println("\u001B[31m验证码已过期\u001B[0m");
                return ResponseEntity.badRequest().body(Map.of("message", "验证码已过期"));
            }

            // 2. 标记验证码为已使用
            try {
                verificationCode.setUsed(true);
                verificationCodeRepository.save(verificationCode);
                System.out.println("\u001B[32m验证码已标记为已使用\u001B[0m");
            } catch (Exception e) {
                System.err.println("\u001B[31m更新验证码状态失败: " + e.getMessage() + "\u001B[0m");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "系统错误，请重试"));
            }

            // 3. 用户处理
            Optional<User> existingUser = userRepository.findByEmail(loginRequest.getEmail());
            User user;
            boolean isNewUser = false;

            if (existingUser.isEmpty()) {
                System.out.println("\u001B[33m用户不存在，准备创建新用户\u001B[0m");
                // 用户不存在，检查是否有正在处理的相同邮箱注册
                if (userRepository.existsByEmail(loginRequest.getEmail())) {
                    System.out.println("\u001B[31m检测到并发用户创建请求\u001B[0m");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "用户正在创建中，请稍后重试"));
                }

                // 自动注册
                user = new User();
                user.setEmail(loginRequest.getEmail());
                user.setUsername(loginRequest.getEmail().split("@")[0]);
                user.setRole(UserRole.ROLE_USER);
                user.setProfileCompleted(false);

                try {
                    System.out.println("\u001B[33m开始创建新用户\u001B[0m");
                    user = userRepository.save(user);
                    System.out.println("\u001B[32m新用户创建成功: " + user.getEmail() + "\u001B[0m");
                    isNewUser = true;
                } catch (DataAccessException e) {
                    System.err.println("\u001B[31m保存新用户时发生数据访问错误: " + e.getMessage() + "\u001B[0m");
                    if (e.getMessage().contains("constraint")) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "该邮箱已被注册，请直接登录"));
                    }
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(Map.of("message", "创建用户失败，请重试"));
                }
            } else {
                user = existingUser.get();
                System.out.println("\u001B[32m找到现有用户: " + user.getEmail() + "\u001B[0m");
            }

            // 4. 生成 JWT token
            try {
                System.out.println("\u001B[33m开始生成 JWT token\u001B[0m");
                String jwt = jwtUtils.generateToken(user.getEmail());
                AuthResponse response = new AuthResponse(jwt, user);
                // 如果是新创建的用户或者资料未完善，都设置为新用户
                response.setNewUser(isNewUser || !user.isProfileCompleted());
                System.out.println("\u001B[32mJWT token 生成成功，newUser=" + response.isNewUser() + "\u001B[0m");
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                System.err.println("\u001B[31m生成 JWT token 时发生错误: " + e.getMessage() + "\u001B[0m");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "登录失败，请重试"));
            }
        } catch (Exception e) {
            System.err.println("\u001B[31m登录过程中发生未预期的错误: " + e.getMessage() + "\u001B[0m");
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "系统错误，请稍后重试"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        try {
            // 验证并解析token
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);

                // 验证token是否有效
                if (!jwtUtils.validateJwtToken(jwtToken)) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("message", "无效的token"));
                }

                String username = jwtUtils.getUserNameFromJwtToken(jwtToken);

                // 记录登出日志
                logger.info("User {} logged out successfully", username);

                return ResponseEntity.ok(Map.of(
                        "message", "登出成功",
                        "username", username));
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "无效的请求头"));
        } catch (Exception e) {
            logger.error("Logout failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "登出过程中发生错误"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (userRepository.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.badRequest().body("该邮箱已被注册");
            }

            VerificationCode verificationCode = verificationCodeRepository
                    .findByEmailAndCodeAndUsedFalse(registerRequest.getEmail(), registerRequest.getCode())
                    .orElseThrow(() -> new RuntimeException("验证码无效"));

            if (verificationCode.isExpired()) {
                throw new RuntimeException("验证码已过期");
            }

            User user = new User();
            user.setEmail(registerRequest.getEmail());
            user.setUsername(registerRequest.getEmail().split("@")[0]);
            user.setRole(UserRole.ROLE_USER);
            userRepository.save(user);

            verificationCode.setUsed(true);
            verificationCodeRepository.save(verificationCode);

            String jwt = jwtUtils.generateToken(user.getEmail());
            return ResponseEntity.ok(new AuthResponse(jwt, user));
        } catch (Exception e) {
            logger.error("注册过程中发生未预期的错误: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("系统错误，请稍后重试");
        }
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        @Email
        private String email;

        @NotBlank
        private String code;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank
        @Email
        private String email;

        @NotBlank
        private String code;
    }

    @Data
    private static class AuthResponse {
        private String accessToken; // 改为 accessToken
        private String tokenType = "Bearer";
        private String email;
        private String username;
        private String role;
        private boolean profileCompleted;
        private boolean newUser;

        public AuthResponse(String token, User user) {
            this.accessToken = token; // 使用 accessToken
            this.email = user.getEmail();
            this.username = user.getUsername();
            this.role = user.getRole().name();
            this.profileCompleted = user.isProfileCompleted();
        }

        public void setNewUser(boolean newUser) {
            this.newUser = newUser;
        }
    }

    @Data
    public static class ProfileUpdateRequest {
        @NotBlank
        private String username;
        @NotBlank
        @Email
        private String email;
        @NotBlank
        private String name;
        @NotBlank
        private String phone;
        private String avatar;
    }

    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileUpdateRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtils.getEmailFromToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新用户信息
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setAvatar(request.getAvatar());
            user.setProfileCompleted(true);
            user = userRepository.save(user);

            // 生成新的token并返回
            String newToken = jwtUtils.generateToken(user.getEmail());
            return ResponseEntity.ok(Map.of(
                    "user", user,
                    "token", newToken,
                    "message", "个人资料更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/upload-img")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtils.getUserEmailFromJwtToken(token.substring(7));
            userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            String fileUrl = fileService.saveImage(file);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", Map.of("url", fileUrl),
                    "message", "图片上传成功"));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "文件上传失败: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", e.getMessage()));
        }
    }

    @PostMapping("/business/register")
    @Transactional
    public ResponseEntity<?> registerBusiness(@Valid @RequestBody BusinessRegisterRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtils.getEmailFromToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 检查用户是否已经是商家
            if (businessRepository.existsByUserId(user.getId())) {
                return ResponseEntity.badRequest().body("该用户已经是商家");
            }

            // 保存营业执照
            String licenseFileName = null;
            if (request.getLicense() != null && !request.getLicense().isEmpty()) {
                licenseFileName = UUID.randomUUID().toString() + ".jpg";
                Path licensePath = Paths.get("uploads/licenses").resolve(licenseFileName);
                Files.createDirectories(licensePath.getParent());
                byte[] licenseBytes = Base64.getDecoder().decode(request.getLicense().split(",")[1]);
                Files.write(licensePath, licenseBytes);
            }

            // 创建新的商家实体
            Business business = new Business();
            business.setUser(user);
            business.setBusinessName(request.getStoreName());
            business.setContactPerson(request.getContactName());
            business.setContactPhone(request.getPhone());
            business.setAddress(request.getAddress());
            business.setBusinessLicense(licenseFileName);
            business.setStatus(Business.BusinessStatus.PENDING);

            // 保存商家信息
            businessRepository.save(business);

            // 更新用户角色
            user.setRole(UserRole.ROLE_BUSINESS);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "message", "商家注册申请已提交，请等待审核",
                    "business", business));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    public static class BusinessRegisterRequest {
        @NotBlank
        private String storeName;
        @NotBlank
        private String contactName;
        @NotBlank
        private String phone;
        @NotBlank
        private String category;
        @NotBlank
        private String address;
        private String license;
    }

    @GetMapping("/profile-status")
    public ResponseEntity<?> getProfileStatus(@RequestHeader("Authorization") String token) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                logger.error("无效的 Authorization header 格式");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("无效的认证信息");
            }

            String jwtToken = token.replace("Bearer ", "");

            // 首先验证 token 的有效性
            if (!jwtUtils.validateJwtToken(jwtToken)) {
                logger.error("Token 验证失败");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("认证已过期，请重新登录");
            }

            String email;
            try {
                email = jwtUtils.getEmailFromToken(jwtToken);
            } catch (Exception e) {
                logger.error("从 Token 中获取邮箱失败: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("认证信息无效，请重新登录");
            }

            Optional<User> userOpt = userRepository.findByEmail(email);

            if (userOpt.isEmpty()) {
                logger.error("未找到用户: {}", email);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }

            User user = userOpt.get();
            return ResponseEntity.ok(Map.of(
                    "profileCompleted", user.isProfileCompleted(),
                    "user", user));
        } catch (Exception e) {
            logger.error("获取用户资料状态时发生错误: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取状态失败，请重试");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Map<String, Object> results = new HashMap<>();
            
            // 搜索普通商品
            Page<Product> normalProducts = query != null && !query.trim().isEmpty() ?
                productRepository.findByNameContainingAndStatus(
                    query.trim(), Product.Status.ACTIVE, PageRequest.of(page, size)) :
                productRepository.findByStatus(Product.Status.ACTIVE, PageRequest.of(page, size));
            
            //普通商品结果和分页信息
            Map<String, Object> normalResult = new HashMap<>();
            normalResult.put("content", normalProducts.getContent().stream()
                .map(this::convertProductToDTO)
                .peek(dto -> dto.put("productType", "NORMAL"))
                .collect(Collectors.toList()));
            normalResult.put("totalPages", normalProducts.getTotalPages());
            normalResult.put("totalElements", normalProducts.getTotalElements());
            results.put("NORMAL", normalResult);
            
            // 搜索闲置商品
            Page<SecondHandProduct> secondHandProducts = query != null && !query.trim().isEmpty() ?
                secondHandProductRepository.findByNameContainingAndStatus(
                    query.trim(), SecondHandProduct.Status.ACTIVE, PageRequest.of(page, size)) :
                secondHandProductRepository.findByStatus(SecondHandProduct.Status.ACTIVE, PageRequest.of(page, size));
            
            //闲置商品结果和分页信息
            Map<String, Object> secondHandResult = new HashMap<>();
            secondHandResult.put("content", secondHandProducts.getContent().stream()
                .map(product -> {
                    Map<String, Object> dto = new HashMap<>();
                    dto.put("id", product.getId());
                    dto.put("name", product.getName());
                    dto.put("description", product.getDescription());
                    dto.put("price", product.getPrice());
                    dto.put("imageUrl", product.getImageUrl());
                    dto.put("status", product.getStatus());
                    dto.put("productType", "SECOND_HAND");
                    dto.put("condition", product.getCondition());
                    
                    // 获取闲置商品类型名称
                    String typeName = "闲置商品";  // 默认值
                    if (product.getType() != null) {
                        Optional<SecondHandProductType> typeOpt = secondHandProductTypeRepository.findById(product.getType().getId());
                        typeName = typeOpt.map(SecondHandProductType::getName).orElse("闲置商品");
                    }
                    dto.put("typeName", typeName);
                    
                    return dto;
                })
                .collect(Collectors.toList()));
            secondHandResult.put("totalPages", secondHandProducts.getTotalPages());
            secondHandResult.put("totalElements", secondHandProducts.getTotalElements());
            results.put("SECOND_HAND", secondHandResult);
            
            // 搜索悬赏任务
            Page<Mission> missions = query != null && !query.trim().isEmpty() ?
                missionRepository.findByTitleContainingAndStatusAndVisibility(
                    query.trim(), Mission.Status.ACTIVE, Mission.Visibility.PUBLIC, PageRequest.of(page, size)) :
                missionRepository.findByStatusAndVisibility(
                    Mission.Status.ACTIVE, Mission.Visibility.PUBLIC, PageRequest.of(page, size));
            
            //悬赏任务结果和分页信息
            Map<String, Object> missionResult = new HashMap<>();
            missionResult.put("content", missions.getContent().stream()
                .map(mission -> {
                    Map<String, Object> dto = new HashMap<>();
                    dto.put("id", mission.getId());
                    dto.put("name", mission.getTitle());
                    dto.put("description", mission.getDescription());
                    dto.put("price", mission.getPrice());
                    String imageUrl = mission.getImages().stream()
                        .min((img1, img2) -> Integer.compare(img1.getSortOrder(), img2.getSortOrder()))
                        .map(MissionImage::getImageUrl)
                        .orElse(null);
                    dto.put("imageUrl", imageUrl);
                    dto.put("status", mission.getStatus());
                    dto.put("productType", "MISSION");
                    dto.put("location", mission.getLocation());
                    dto.put("deadline", mission.getDeadline());
                    dto.put("timeLimit", mission.getTimeLimit());
                    dto.put("publisherContactType", mission.getPublisherContactType());
                    dto.put("publisherContact", mission.getPublisherContact());
                    return dto;
                })
                .collect(Collectors.toList()));
            missionResult.put("totalPages", missions.getTotalPages());
            missionResult.put("totalElements", missions.getTotalElements());
            results.put("MISSION", missionResult);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", results,
                    "message", "搜索成功"));
        } catch (Exception e) {
            logger.error("搜索失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "搜索失败: " + e.getMessage()));
        }
    }

    private Map<String, Object> convertProductToDTO(Product product) {
        Map<String, Object> dto = new HashMap<>();
        dto.put("id", product.getId());
        dto.put("name", product.getName());
        dto.put("description", product.getDescription());
        dto.put("price", product.getPrice());
        dto.put("imageUrl", product.getImageUrl());
        dto.put("status", product.getStatus());
        dto.put("typeName", product.getType().getName());
        return dto;
    }
}
