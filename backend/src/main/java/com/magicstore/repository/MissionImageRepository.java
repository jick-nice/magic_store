package com.magicstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.MissionImage;

@Repository
public interface MissionImageRepository extends JpaRepository<MissionImage, Long> {
    
    // 根据任务ID查找所有图片
    List<MissionImage> findByMissionIdOrderBySortOrder(Long missionId);
    
    // 根据任务ID删除所有图片
    void deleteByMissionId(Long missionId);
    
    // 根据任务ID和排序顺序查找图片
    MissionImage findByMissionIdAndSortOrder(Long missionId, Integer sortOrder);
    
    // 统计任务的图片数量
    long countByMissionId(Long missionId);
} 