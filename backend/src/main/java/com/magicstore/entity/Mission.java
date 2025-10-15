package com.magicstore.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.CascadeType;

@Data
@Entity
@NoArgsConstructor
@Table(name = "missions")
public class Mission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private String location;

    private LocalDateTime deadline;

    private Integer timeLimit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibility visibility = Visibility.PUBLIC;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "publisher_id", nullable = false)
    @JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
    @JsonIdentityReference(alwaysAsId = true)
    private User publisher;

    @Enumerated(EnumType.STRING)
    @Column(name = "publisher_contact_type", nullable = false)
    private ContactType publisherContactType;

    @Column(name = "publisher_contact", nullable = false)
    private String publisherContact;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "accepter_id")
    @JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
    @JsonIdentityReference(alwaysAsId = true)
    private User accepter;

    @Enumerated(EnumType.STRING)
    @Column(name = "accepter_contact_type")
    private ContactType accepterContactType;

    @Column(name = "accepter_contact")
    private String accepterContact;

    @Column(name = "accept_time")
    private LocalDateTime acceptTime;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "mission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MissionImage> images = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addImage(MissionImage image) {
        images.add(image);
        image.setMission(this);
        image.setSortOrder(images.size() - 1);
    }

    public void removeImage(MissionImage image) {
        images.remove(image);
        image.setMission(null);
    }

    // 任务状态枚举
    public enum Status {
        ACTIVE,      // 显示中
        HIDDEN,      // 隐藏
        ACCEPTED,    // 已接取
        IN_PROGRESS, // 进行中
        TIMEOUT,     // 超时未完成
        COMPLETED    // 已完成
    }

    // 可见性枚举
    public enum Visibility {
        PUBLIC,  // 公开
        PRIVATE  // 仅相关人可见
    }

    // 联系方式类型枚举
    public enum ContactType {
        EMAIL,   // 邮箱
        PHONE,   // 电话
        WECHAT,  // 微信
        QQ       // QQ
    }
} 