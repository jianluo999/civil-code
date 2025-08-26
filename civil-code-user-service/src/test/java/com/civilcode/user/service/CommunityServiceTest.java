package com.civilcode.user.service;

import com.civilcode.common.exception.BusinessException;
import com.civilcode.user.entity.CommunityPost;
import com.civilcode.user.entity.CommunityReply;
import com.civilcode.user.entity.StudyGroup;
import com.civilcode.user.repository.CommunityPostRepository;
import com.civilcode.user.repository.CommunityReplyRepository;
import com.civilcode.user.repository.StudyGroupRepository;
import com.civilcode.user.service.impl.CommunityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 社区服务测试类 - 验证法律学习共同体的核心功能
 */
@ExtendWith(MockitoExtension.class)
class CommunityServiceTest {

    @Mock
    private CommunityPostRepository postRepository;

    @Mock
    private CommunityReplyRepository replyRepository;

    @Mock
    private StudyGroupRepository studyGroupRepository;

    @InjectMocks
    private CommunityServiceImpl communityService;

    private CommunityPost testPost;
    private CommunityReply testReply;
    private StudyGroup testGroup;
    private Long testUserId = 1L;
    private Long testPostId = 1L;
    private Long testGroupId = 1L;

    @BeforeEach
    void setUp() {
        // 设置测试帖子
        testPost = new CommunityPost();
        testPost.setId(testPostId);
        testPost.setUserId(testUserId);
        testPost.setTitle("测试帖子标题");
        testPost.setContent("测试帖子内容");
        testPost.setPostType(CommunityPost.PostType.QUESTION);
        testPost.setCategory(CommunityPost.PostCategory.CIVIL_LAW);
        testPost.setStatus(CommunityPost.PostStatus.NORMAL);
        testPost.setCreatedAt(LocalDateTime.now());

        // 设置测试回复
        testReply = new CommunityReply();
        testReply.setId(1L);
        testReply.setPostId(testPostId);
        testReply.setUserId(testUserId);
        testReply.setContent("测试回复内容");
        testReply.setCreatedAt(LocalDateTime.now());

        // 设置测试学习小组
        testGroup = new StudyGroup();
        testGroup.setId(testGroupId);
        testGroup.setCreatorId(testUserId);
        testGroup.setGroupName("测试学习小组");
        testGroup.setDescription("测试小组描述");
        testGroup.setGroupType(StudyGroup.GroupType.STUDY);
        testGroup.setStudyArea(StudyGroup.StudyArea.CIVIL_LAW);
        testGroup.setMaxMembers(10);
        testGroup.setCurrentMembers(1);
        testGroup.setStatus(StudyGroup.GroupStatus.ACTIVE);
        testGroup.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testCreatePost() {
        when(postRepository.save(any(CommunityPost.class))).thenReturn(testPost);

        CommunityPost result = communityService.createPost(
            testUserId, 
            "测试标题", 
            "测试内容", 
            CommunityPost.PostType.QUESTION, 
            CommunityPost.PostCategory.CIVIL_LAW, 
            Arrays.asList("测试", "法律")
        );

        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        verify(postRepository).save(any(CommunityPost.class));
    }

    @Test
    void testGetPostDetails() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(CommunityPost.class))).thenReturn(testPost);

        CommunityPost result = communityService.getPostDetails(testPostId);

        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        verify(postRepository).save(any(CommunityPost.class));
    }

    @Test
    void testGetPostDetailsNotFound() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            communityService.getPostDetails(testPostId);
        });
    }

    @Test
    void testUpdatePost() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(CommunityPost.class))).thenReturn(testPost);

        CommunityPost result = communityService.updatePost(
            testPostId, 
            testUserId, 
            "更新后的标题", 
            "更新后的内容", 
            Arrays.asList("更新", "标签")
        );

        assertNotNull(result);
        verify(postRepository).save(any(CommunityPost.class));
    }

    @Test
    void testUpdatePostPermissionDenied() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        assertThrows(BusinessException.class, () -> {
            communityService.updatePost(
                testPostId, 
                999L, // 不同的用户ID
                "更新后的标题", 
                "更新后的内容", 
                Arrays.asList("更新", "标签")
            );
        });
    }

    @Test
    void testDeletePost() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        doNothing().when(postRepository).delete(testPost);

        boolean result = communityService.deletePost(testPostId, testUserId);

        assertTrue(result);
        verify(postRepository).delete(testPost);
    }

    @Test
    void testDeletePostPermissionDenied() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        assertThrows(BusinessException.class, () -> {
            communityService.deletePost(testPostId, 999L); // 不同的用户ID
        });
    }

    @Test
    void testCreateReply() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(replyRepository.save(any(CommunityReply.class))).thenReturn(testReply);
        when(postRepository.save(any(CommunityPost.class))).thenReturn(testPost);

        CommunityReply result = communityService.createReply(
            testPostId, 
            testUserId, 
            "测试回复内容", 
            null, 
            CommunityReply.ReplyType.NORMAL
        );

        assertNotNull(result);
        verify(replyRepository).save(any(CommunityReply.class));
        verify(postRepository).save(any(CommunityPost.class));
    }

    @Test
    void testCreateStudyGroup() {
        when(studyGroupRepository.save(any(StudyGroup.class))).thenReturn(testGroup);

        StudyGroup result = communityService.createStudyGroup(
            testUserId, 
            "测试小组", 
            "测试描述", 
            StudyGroup.GroupType.STUDY, 
            StudyGroup.StudyArea.CIVIL_LAW, 
            10
        );

        assertNotNull(result);
        assertEquals(testGroupId, result.getId());
        verify(studyGroupRepository).save(any(StudyGroup.class));
    }

    @Test
    void testJoinStudyGroup() {
        when(studyGroupRepository.findById(testGroupId)).thenReturn(Optional.of(testGroup));
        when(studyGroupRepository.save(any(StudyGroup.class))).thenReturn(testGroup);

        boolean result = communityService.joinStudyGroup(testGroupId, 2L);

        assertTrue(result);
        verify(studyGroupRepository).save(any(StudyGroup.class));
    }

    @Test
    void testJoinStudyGroupFull() {
        testGroup.setCurrentMembers(10); // 已满员
        when(studyGroupRepository.findById(testGroupId)).thenReturn(Optional.of(testGroup));

        assertThrows(BusinessException.class, () -> {
            communityService.joinStudyGroup(testGroupId, 2L);
        });
    }

    @Test
    void testGetCommunityStatistics() {
        when(postRepository.count()).thenReturn(100L);
        when(replyRepository.count()).thenReturn(500L);
        when(studyGroupRepository.count()).thenReturn(20L);
        when(postRepository.countDistinctUsers()).thenReturn(50L);

        var result = communityService.getCommunityStatistics();

        assertNotNull(result);
        assertEquals(100L, result.get("totalPosts"));
        assertEquals(500L, result.get("totalReplies"));
        assertEquals(20L, result.get("totalStudyGroups"));
        assertEquals(50L, result.get("activeUsers"));
    }

    @Test
    void testGetUserCommunityStats() {
        when(postRepository.countByUserId(testUserId)).thenReturn(10L);
        when(replyRepository.countByUserId(testUserId)).thenReturn(25L);
        when(postRepository.sumLikesByUserId(testUserId)).thenReturn(150L);
        when(replyRepository.countBestAnswersByUserId(testUserId)).thenReturn(3L);

        var result = communityService.getUserCommunityStats(testUserId);

        assertNotNull(result);
        assertEquals(10L, result.get("postCount"));
        assertEquals(25L, result.get("replyCount"));
        assertEquals(150L, result.get("totalLikes"));
        assertEquals(3L, result.get("bestAnswers"));
    }

    @Test
    void testGetUserCommunityHonors() {
        when(postRepository.countByUserId(testUserId)).thenReturn(15L);
        when(replyRepository.countByUserId(testUserId)).thenReturn(30L);
        when(postRepository.sumLikesByUserId(testUserId)).thenReturn(200L);
        when(replyRepository.countBestAnswersByUserId(testUserId)).thenReturn(8L);

        var result = communityService.getUserCommunityHonors(testUserId);

        assertNotNull(result);
        assertTrue(result.containsKey("honors"));
        assertTrue(result.containsKey("level"));
        
        @SuppressWarnings("unchecked")
        List<String> honors = (List<String>) result.get("honors");
        assertTrue(honors.contains("活跃发帖者"));
        assertTrue(honors.contains("优秀解答者"));
        assertTrue(honors.contains("受欢迎用户"));
    }

    @Test
    void testAdoptBestAnswer() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(replyRepository.findById(1L)).thenReturn(Optional.of(testReply));
        when(postRepository.save(any(CommunityPost.class))).thenReturn(testPost);
        when(replyRepository.save(any(CommunityReply.class))).thenReturn(testReply);

        boolean result = communityService.adoptBestAnswer(testPostId, 1L, testUserId);

        assertTrue(result);
        verify(postRepository).save(any(CommunityPost.class));
        verify(replyRepository).save(any(CommunityReply.class));
    }

    @Test
    void testAdoptBestAnswerPermissionDenied() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        assertThrows(BusinessException.class, () -> {
            communityService.adoptBestAnswer(testPostId, 1L, 999L); // 不同的用户ID
        });
    }
}
