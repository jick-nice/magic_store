package com.magicstore.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.magicstore.entity.Mission;
import com.magicstore.entity.MissionImage;
import com.magicstore.entity.User;
import com.magicstore.repository.MissionImageRepository;
import com.magicstore.repository.MissionRepository;
import com.magicstore.repository.UserRepository;

import lombok.Data;

@RestController
@RequestMapping("/missions")
public class MissionController {

    // API响应封装类
    @Data
    private static class ApiResponse {
        private Object data;
        private String message;

        public ApiResponse(Object data) {
            this.data = data;
        }

        public ApiResponse(String message) {
            this.message = message;
        }
    }

    // DTO类用于数据传输
    @Data
    private static class MissionDTO {
        private Long id;
        private String title;
        private String description;
        private BigDecimal price;
        private String location;
        private String status;
        private String visibility;
        private LocalDateTime deadline;
        private Integer timeLimit;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime acceptTime;

        private String publisherEmail;
        private String publisherName;
        private String publisherContact;
        private String publisherContactType;
        private String publisherAvatar;

        private String accepterEmail;
        private String accepterName;
        private String accepterContact;
        private String accepterContactType;
        private List<String> images; // 添加图片URL列表字段
    }

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MissionImageRepository missionImageRepository;

    // 分页获取所有悬赏
    @GetMapping
    public ResponseEntity<?> getMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            LocalDateTime now = LocalDateTime.now();
            Page<Mission> missions = missionRepository.findValidMissions(
                    Mission.Visibility.PUBLIC,
                    now,
                    PageRequest.of(page, size));

            // 转换为DTO
            Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
            return ResponseEntity.ok(missionDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("获取悬赏列表失败");
        }
    }

    // 搜索悬赏
    @GetMapping("/search")
    public ResponseEntity<?> searchMissions(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Mission> missions = missionRepository.findByTitleContainingOrDescriptionContainingAndVisibility(
                query, query, Mission.Visibility.PUBLIC,
                PageRequest.of(page, size));
        // 转换为DTO
        Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
        return ResponseEntity.ok(new ApiResponse(missionDTOs));
    }

    // 发布悬赏
    @PostMapping
    public ResponseEntity<?> createMission(@RequestBody MissionDTO missionDTO, Authentication authentication) {
        try {
            User publisher = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Mission mission = new Mission();
            mission.setTitle(missionDTO.getTitle());
            mission.setDescription(missionDTO.getDescription());
            mission.setPrice(missionDTO.getPrice());
            mission.setLocation(missionDTO.getLocation());
            mission.setDeadline(missionDTO.getDeadline());
            mission.setStatus(Mission.Status.ACTIVE);
            mission.setVisibility(Mission.Visibility.PUBLIC);
            mission.setPublisher(publisher);
            mission.setCreatedAt(LocalDateTime.now());
            mission.setUpdatedAt(LocalDateTime.now());
            
            // 设置发布者联系方式
            mission.setPublisherContact(missionDTO.getPublisherContact());
            mission.setPublisherContactType(Mission.ContactType.valueOf(missionDTO.getPublisherContactType()));

            // 处理图片
            if (missionDTO.getImages() != null && !missionDTO.getImages().isEmpty()) {
                int sortOrder = 0; // 初始化排序顺序
                for (String imageUrl : missionDTO.getImages()) {
                    MissionImage missionImage = new MissionImage();
                    missionImage.setImageUrl(imageUrl);
                    missionImage.setCreatedAt(LocalDateTime.now());
                    missionImage.setSortOrder(sortOrder++); // 设置并递增排序顺序
                    mission.addImage(missionImage);
                }
            }

            // 保存任务（会级联保存图片）
            Mission savedMission = missionRepository.save(mission);

            return ResponseEntity.ok(new ApiResponse(convertToDTO(savedMission)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage()));
        }
    }

    // 编辑悬赏
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMission(
            @PathVariable Long id,
            @RequestBody Mission mission,
            Authentication authentication) {
        Mission existingMission = missionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        if (!existingMission.getPublisher().getEmail().equals(authentication.getName())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Not authorized"));
        }

        existingMission.setTitle(mission.getTitle());
        existingMission.setDescription(mission.getDescription());
        existingMission.setPrice(mission.getPrice());
        existingMission.setLocation(mission.getLocation());
        existingMission.setDeadline(mission.getDeadline());
        existingMission.setTimeLimit(mission.getTimeLimit());

        // 更新联系方式
        if (mission.getPublisherContactType() != null) {
            existingMission.setPublisherContactType(mission.getPublisherContactType());
        }
        if (mission.getPublisherContact() != null) {
            existingMission.setPublisherContact(mission.getPublisherContact());
        }

        Mission updatedMission = missionRepository.save(existingMission);
        // 转换为DTO后返回
        MissionDTO missionDTO = convertToDTO(updatedMission);
        return ResponseEntity.ok(new ApiResponse(missionDTO));
    }

    // 删除悬赏
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMission(
            @PathVariable Long id,
            Authentication authentication) {
        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        if (!mission.getPublisher().getEmail().equals(authentication.getName())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Not authorized"));
        }

        missionRepository.delete(mission);
        return ResponseEntity.ok(new ApiResponse("Mission deleted successfully"));
    }

    // 修改悬赏可见性（上架/下架）
    @PutMapping("/{id}/visibility")
    public ResponseEntity<?> toggleVisibility(
            @PathVariable Long id,
            Authentication authentication) {
        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mission not found"));

        if (!mission.getPublisher().getEmail().equals(authentication.getName())) {
            return ResponseEntity.badRequest().body(new ApiResponse("Not authorized"));
        }

        mission.setVisibility(mission.getVisibility() == Mission.Visibility.PUBLIC ? Mission.Visibility.PRIVATE
                : Mission.Visibility.PUBLIC);
        Mission updatedMission = missionRepository.save(mission);
        return ResponseEntity.ok(new ApiResponse(updatedMission));
    }

    // 获取我发布的悬赏
    @GetMapping("/my-published")
    public ResponseEntity<?> getMyPublishedMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        Page<Mission> missions;
        if (status != null && !status.equals("all")) {
            missions = missionRepository.findByPublisherEmailAndStatusOrderByCreatedAtDesc(
                    authentication.getName(),
                    Mission.Status.valueOf(status.toUpperCase()),
                    PageRequest.of(page, size));
        } else {
            missions = missionRepository.findByPublisherEmailOrderByCreatedAtDesc(
                    authentication.getName(),
                    PageRequest.of(page, size));
        }
        // 使用 DTO 转换避免循环引用
        Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
        return ResponseEntity.ok(missionDTOs);
    }

    // 获取我接取的悬赏
    @GetMapping("/my-accepted")
    public ResponseEntity<?> getMyAcceptedMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        try {
            Page<Mission> missions;
            if (status != null && !status.equals("all")) {
                missions = missionRepository.findByAccepterEmailAndStatusOrderByAcceptTimeDesc(
                    authentication.getName(),
                    Mission.Status.valueOf(status.toUpperCase()),
                    PageRequest.of(page, size));
            } else {
                missions = missionRepository.findByAccepterEmailOrderByAcceptTimeDesc(
                    authentication.getName(),
                    PageRequest.of(page, size));
            }

            // 使用 DTO 转换避免循环引用
            Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
            return ResponseEntity.ok(missionDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 接取悬赏
    @PostMapping("/{id}/accept")
    public ResponseEntity<?> acceptMission(@PathVariable Long id, Authentication authentication) {
        try {
            Mission mission = missionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("任务不存在"));

            // 检查任务是否已过期
            LocalDateTime now = LocalDateTime.now();
            
            // 检查截止时间
            if (mission.getDeadline() != null && now.isAfter(mission.getDeadline())) {
                mission.setStatus(Mission.Status.TIMEOUT);
                missionRepository.save(mission);
                return ResponseEntity.badRequest().body("任务已过期");
            }

            if (mission.getStatus() != Mission.Status.ACTIVE) {
                return ResponseEntity.badRequest().body("该任务已不可接取");
            }

            User accepter = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 检查是否是自己的任务
            if (mission.getPublisher().getEmail().equals(authentication.getName())) {
                return ResponseEntity.badRequest().body("不能接取自己发布的任务");
            }

            mission.setAccepter(accepter);
            mission.setStatus(Mission.Status.ACCEPTED);
            mission.setAcceptTime(now);  // 记录接单时间

            // 设置接受者联系方式
            mission.setAccepterContact(accepter.getContact());
            mission.setAccepterContactType(Mission.ContactType.QQ);

            Mission updatedMission = missionRepository.save(mission);
            return ResponseEntity.ok(convertToDTO(updatedMission));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DTO转换方法
    private MissionDTO convertToDTO(Mission mission) {
        MissionDTO dto = new MissionDTO();
        
        // 复制基本属性
        dto.setId(mission.getId());
        dto.setTitle(mission.getTitle());
        dto.setDescription(mission.getDescription());
        dto.setPrice(mission.getPrice());
        dto.setLocation(mission.getLocation());
        dto.setStatus(mission.getStatus().toString());
        dto.setVisibility(mission.getVisibility().toString());
        dto.setDeadline(mission.getDeadline());
        dto.setTimeLimit(mission.getTimeLimit());
        dto.setCreatedAt(mission.getCreatedAt());
        dto.setUpdatedAt(mission.getUpdatedAt());
        dto.setAcceptTime(mission.getAcceptTime());

        // 设置发布者信息
        if (mission.getPublisher() != null) {
            User publisher = mission.getPublisher();
            dto.setPublisherEmail(publisher.getEmail());
            dto.setPublisherName(publisher.getUsername());
            dto.setPublisherAvatar(publisher.getAvatar());
            dto.setPublisherContact(mission.getPublisherContact());
            dto.setPublisherContactType(mission.getPublisherContactType().toString());
        }

        // 设置接受者信息
        if (mission.getAccepter() != null) {
            User accepter = mission.getAccepter();
            dto.setAccepterEmail(accepter.getEmail());
            dto.setAccepterName(accepter.getUsername());
            dto.setAccepterContact(mission.getAccepterContact());
            dto.setAccepterContactType(mission.getAccepterContactType() != null ? 
                mission.getAccepterContactType().toString() : null);
        }

        // 获取图片URL列表，避免循环引用
        List<String> imageUrls = mission.getImages().stream()
            .map(MissionImage::getImageUrl)
            .collect(Collectors.toList());
        dto.setImages(imageUrls);

        return dto;
    }

    // 获取我接取的任务
    @GetMapping("/missions/my-accepted")
    public ResponseEntity<?> getMyAcceptedMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Page<Mission> missions = missionRepository.findByAccepterOrderByCreatedAtDesc(
                    user,
                    PageRequest.of(page, size));

            Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
            return ResponseEntity.ok(new ApiResponse(missionDTOs));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage()));
        }
    }

    // 获取我发布的任务
    @GetMapping("/missions/my-published")
    public ResponseEntity<?> getMyPublishedMissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Mission.Status status,
            Authentication authentication) {
        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Page<Mission> missions;
            if (status != null) {
                missions = missionRepository.findByPublisherAndStatusOrderByCreatedAtDesc(
                        user, status, PageRequest.of(page, size));
            } else {
                missions = missionRepository.findByPublisherOrderByCreatedAtDesc(
                        user, PageRequest.of(page, size));
            }

            Page<MissionDTO> missionDTOs = missions.map(this::convertToDTO);
            return ResponseEntity.ok(new ApiResponse(missionDTOs));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(e.getMessage()));
        }
    }

    // 确认任务完成
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeMission(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Mission mission = missionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("任务不存在"));

            // 验证是否为接单者
            if (!mission.getAccepter().getEmail().equals(authentication.getName())) {
                return ResponseEntity.badRequest().body("没有权限");
            }

            // 检查任务状态
            if (mission.getStatus() != Mission.Status.ACCEPTED) {
                return ResponseEntity.badRequest().body("任务状态不正确");
            }

            mission.setStatus(Mission.Status.COMPLETED);
            mission.setUpdatedAt(LocalDateTime.now());
            
            Mission updatedMission = missionRepository.save(mission);
            return ResponseEntity.ok(convertToDTO(updatedMission));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 中途取消任务
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelMission(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Mission mission = missionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("任务不存在"));

            // 验证是否为接单者
            if (!mission.getAccepter().getEmail().equals(authentication.getName())) {
                return ResponseEntity.badRequest().body("没有权限");
            }

            // 检查任务状态
            if (mission.getStatus() != Mission.Status.ACCEPTED) {
                return ResponseEntity.badRequest().body("任务状态不正确");
            }

            // 重置任务状态为可接单
            mission.setStatus(Mission.Status.ACTIVE);
            mission.setAccepter(null);
            mission.setAccepterContact(null);
            mission.setAccepterContactType(null);
            mission.setAcceptTime(null);
            mission.setUpdatedAt(LocalDateTime.now());
            
            Mission updatedMission = missionRepository.save(mission);
            return ResponseEntity.ok(convertToDTO(updatedMission));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}