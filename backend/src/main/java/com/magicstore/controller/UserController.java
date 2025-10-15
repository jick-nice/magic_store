package com.magicstore.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.magicstore.entity.User;
import com.magicstore.repository.UserRepository;
import com.magicstore.security.JwtTokenProvider;
import com.magicstore.service.FileService;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.Data;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private FileService fileService;

    @PostMapping("/upload-avatar")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 保存文件并获取路径
            String avatarPath = fileService.saveAvatar(file);

            // 保存路径到数据库
            user.setAvatar(avatarPath);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of("avatar", avatarPath));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("code", 200);
            userInfo.put("email", user.getEmail());
            userInfo.put("username", user.getUsername());
            userInfo.put("avatar", user.getAvatar());
            userInfo.put("profileCompleted", user.isProfileCompleted());
            userInfo.put("enabled", user.isEnabled());
            userInfo.put("role", user.getRole());

            // 如果用户资料未完善，返回特定状态码
            if (!user.isProfileCompleted()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "请先完善个人资料");
                response.put("code", "PROFILE_INCOMPLETE");
                response.put("data", userInfo);
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.ok(userInfo);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/membership-info")
    public ResponseEntity<?> getMembershipInfo(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            LocalDateTime registerTime = user.getCreatedAt();
            long daysSinceRegistration = ChronoUnit.DAYS.between(registerTime, LocalDateTime.now());

            Map<String, Object> response = new HashMap<>();
            response.put("email", email);
            response.put("registerDate", registerTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            response.put("memberDays", daysSinceRegistration);
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", response,
                    "message", "获取会员信息成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("/profile-status")
    public ResponseEntity<?> getProfileStatus(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            return ResponseEntity.ok(Map.of(
                    "profileCompleted", user.isProfileCompleted(),
                    "user", Map.of(
                            "id", user.getId(),
                            "email", user.getEmail(),
                            "username", user.getUsername(),
                            "avatar", user.getAvatar(),
                            "profileCompleted", user.isProfileCompleted(),
                            "enabled", user.isEnabled(),
                            "role", user.getRole())));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<?> updateProfile(@Valid @RequestBody ProfileUpdateRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String currentEmail = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(currentEmail)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            boolean emailChanged = false;

            // 只更新请求中包含的字段
            if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                if (!currentEmail.equals(request.getEmail().trim())) {
                    user.setEmail(request.getEmail().trim());
                    emailChanged = true;
                }
            }

            if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
                user.setUsername(request.getUsername().trim());
            }

            if (request.getAvatar() != null) {
                user.setAvatar(request.getAvatar());
            }

            user.setProfileCompleted(true);
            user = userRepository.save(user);

            // 如果邮箱改变了，返回特殊状态码和消息，提示前端需要重新登录
            if (emailChanged) {
                return ResponseEntity.ok()
                        .header("X-Require-Relogin", "true")
                        .body(Map.of(
                                "message", "邮箱已更新，请重新登录",
                                "requireRelogin", true,
                                "user", user));
            }

            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/avatars/{fileName}")
    public ResponseEntity<?> getAvatar(@PathVariable String fileName) {
        try {
            User user = userRepository.findByAvatarEndingWith(fileName)
                    .orElseThrow(() -> new RuntimeException("头像不存在"));
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
                    .body(user.getAvatar());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    public static class ProfileUpdateRequest {
        @Email
        private String email;
        private String username;
        private String avatar;
    }
}
