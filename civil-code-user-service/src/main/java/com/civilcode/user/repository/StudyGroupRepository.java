package com.civilcode.user.repository;

import com.civilcode.user.entity.StudyGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 学习小组数据访问接口 - 团体学习的数据守护者
 */
@Repository
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {
    
    /**
     * 根据学习领域和小组类型查找
     */
    Page<StudyGroup> findByStudyAreaAndGroupTypeAndStatusOrderByActivityScoreDesc(
        StudyGroup.StudyArea studyArea,
        StudyGroup.GroupType groupType,
        StudyGroup.GroupStatus status,
        Pageable pageable);
    
    /**
     * 根据学习领域查找
     */
    Page<StudyGroup> findByStudyAreaAndStatusOrderByActivityScoreDesc(
        StudyGroup.StudyArea studyArea,
        StudyGroup.GroupStatus status,
        Pageable pageable);
    
    /**
     * 根据小组类型查找
     */
    Page<StudyGroup> findByGroupTypeAndStatusOrderByActivityScoreDesc(
        StudyGroup.GroupType groupType,
        StudyGroup.GroupStatus status,
        Pageable pageable);
    
    /**
     * 根据状态查找
     */
    Page<StudyGroup> findByStatusOrderByActivityScoreDesc(
        StudyGroup.GroupStatus status,
        Pageable pageable);
    
    /**
     * 查找用户创建的小组
     */
    List<StudyGroup> findByCreatorIdAndStatusOrderByCreatedAtDesc(
        Long creatorId,
        StudyGroup.GroupStatus status);
    
    /**
     * 搜索学习小组
     */
    @Query("SELECT sg FROM StudyGroup sg WHERE sg.status = 'ACTIVE' " +
           "AND (sg.groupName LIKE %:keyword% OR sg.description LIKE %:keyword%) " +
           "AND (:studyArea IS NULL OR sg.studyArea = :studyArea) " +
           "AND (:groupType IS NULL OR sg.groupType = :groupType) " +
           "ORDER BY sg.activityScore DESC")
    Page<StudyGroup> searchGroups(
        @Param("keyword") String keyword,
        @Param("studyArea") StudyGroup.StudyArea studyArea,
        @Param("groupType") StudyGroup.GroupType groupType,
        Pageable pageable);
}
