package com.magicstore.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.Mission;
import com.magicstore.entity.User;

@Repository
public interface MissionRepository extends JpaRepository<Mission, Long> {
    
    // 查找公开的悬赏
    @Query("SELECT m FROM Mission m WHERE m.visibility = :visibility " +
           "AND (m.deadline IS NULL OR m.deadline > :now) " +
           "AND m.status = 'ACTIVE' " +
           "ORDER BY m.createdAt DESC")
    Page<Mission> findValidMissions(
            @Param("visibility") Mission.Visibility visibility,
            @Param("now") LocalDateTime now,
            Pageable pageable);
    
    // 搜索悬赏
    Page<Mission> findByTitleContainingOrDescriptionContainingAndVisibility(
            String title, String description, Mission.Visibility visibility, PageRequest pageable);
    
    // 根据标题搜索且状态为ACTIVE的任务
    Page<Mission> findByTitleContainingAndStatusAndVisibility(
            String title, 
            Mission.Status status,
            Mission.Visibility visibility,
            Pageable pageable
    );
    
    // 获取所有状态为ACTIVE的任务
    Page<Mission> findByStatusAndVisibility(
            Mission.Status status,
            Mission.Visibility visibility,
            Pageable pageable
    );
    
    // 查找用户发布的悬赏
    Page<Mission> findByPublisherEmailOrderByCreatedAtDesc(String publisherEmail, PageRequest pageable);
    
    // 按状态查找用户发布的悬赏
    Page<Mission> findByPublisherEmailAndStatusOrderByCreatedAtDesc(
            String publisherEmail, Mission.Status status, PageRequest pageable);
    
    // 查找用户接取的悬赏
    Page<Mission> findByAccepterEmailOrderByAcceptTimeDesc(String accepterEmail, PageRequest pageable);
    
    // 按状态查找用户接取的悬赏
    Page<Mission> findByAccepterEmailAndStatusOrderByAcceptTimeDesc(
            String accepterEmail, Mission.Status status, PageRequest pageable);
    
    // 查找用户接取的任务
    Page<Mission> findByAccepterOrderByCreatedAtDesc(User accepter, Pageable pageable);
    
    // 查找用户发布的任务（按状态筛选）
    Page<Mission> findByPublisherAndStatusOrderByCreatedAtDesc(User publisher, Mission.Status status, Pageable pageable);
    
    // 查找用户发布的所有任务
    Page<Mission> findByPublisherOrderByCreatedAtDesc(User publisher, Pageable pageable);

    List<Mission> findByStatusAndTimeLimitNotNull(Mission.Status status);
    List<Mission> findByStatusAndDeadlineNotNull(Mission.Status status);
    List<Mission> findByStatus(Mission.Status status);
} 