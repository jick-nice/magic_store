package com.magicstore.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "second_hand_products")
public class SecondHandProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "type_id", nullable = false)
    private SecondHandProductType type;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "old_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal oldPrice;

    @Column(name = "image_url", length = 200)
    private String imageUrl;

    @Convert(converter = ConditionConverter.class)
    @Column(name = "`condition`")
    private Condition condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 商品状况枚举
    public enum Condition {
        @JsonProperty("new")
        NEW,            // 全新
        @JsonProperty("almost_new")
        ALMOST_NEW,     // 几乎全新
        @JsonProperty("good")
        GOOD,           // 良好
        @JsonProperty("may_good")
        MAY_GOOD,       // 还行
        @JsonProperty("others")
        OTHERS;         // 其他

        @JsonValue  // 序列化时转换为小写
        public String getValue() {
            return this.name().toLowerCase();
        }

        @JsonCreator  // 反序列化时从小写转换为枚举
        public static Condition fromValue(String value) {
            if (value == null) {
                return null;
            }
            //特殊处理
            if (value.equals("others")) {
                return OTHERS;
            }
            // 其他枚举值的处理
            for (Condition c : values()) {
                if (c.getValue().equals(value)) {
                    return c;
                }
            }
            throw new IllegalArgumentException("Invalid condition: " + value);
        }
    }

    // 商品状态枚举
    public enum Status {
        ACTIVE,     // 在售
        SOLD,       // 已售出
        DISCONTINUED // 已下架
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // 在 SecondHandProduct 类中添加内部类
    @Converter(autoApply = true)
    public static class ConditionConverter implements AttributeConverter<Condition, String> {
        @Override
        public String convertToDatabaseColumn(Condition condition) {
            return condition == null ? null : condition.getValue();
        }

        @Override
        public Condition convertToEntityAttribute(String dbData) {
            return dbData == null ? null : Condition.fromValue(dbData);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}