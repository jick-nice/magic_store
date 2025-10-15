package com.magicstore.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "dou_area")
@Data
public class Region {
    @Id
    @Column(name = "area_id")
    private Integer areaId;

    @Column(name = "parent_id")
    private Integer parentId;

    @Column(name = "name")
    private String name;

    @Transient  // 这个字段不映射到数据库
    private List<Region> children;
}