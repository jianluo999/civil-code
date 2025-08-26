/**
 * 社区服务API - 法律学习共同体的数字纽带
 * 如社区管理员，维护法律学习社区的和谐秩序
 */

import { request, ApiResponse, PageResponse } from './index'

// 社区相关类型定义
export interface CommunityPost {
  id: number
  userId: number
  title: string
  content: string
  postType: 'QUESTION' | 'SHARING' | 'DISCUSSION'
  category: string
  tags: string[]
  viewCount: number
  replyCount: number
  likeCount: number
  favoriteCount: number
  isTop: boolean
  isEssence: boolean
  status: 'PUBLISHED' | 'DRAFT' | 'DELETED'
  createTime: string
  updateTime: string
}

export interface CommunityUser {
  id: number
  username: string
  email: string
  avatar: string
  postCount: number
  replyCount: number
  reputation: number
  status: 'ACTIVE' | 'INACTIVE' | 'BANNED'
  createTime: string
  lastLoginTime: string
}

export interface CommunityReply {
  id: number
  postId: number
  userId: number
  content: string
  parentId: number | null
  replyType: 'COMMENT' | 'REPLY'
  likeCount: number
  status: 'PUBLISHED' | 'DELETED'
  createTime: string
  updateTime: string
}

export interface CommunityStats {
  totalPosts: number
  totalReplies: number
  activeUsers: number
  totalLikes: number
  todayPosts: number
  todayUsers: number
  popularCategories: string[]
  avgResponseTime: number
}

export interface CreatePostRequest {
  userId: number
  title: string
  content: string
  postType: 'QUESTION' | 'SHARING' | 'DISCUSSION'
  category: string
  tags: string[]
}

export interface PostQueryParams {
  category?: string
  postType?: string
  keyword?: string
  page?: number
  size?: number
}

export interface UserQueryParams {
  keyword?: string
  status?: string
  page?: number
  size?: number
}

/**
 * 社区API服务类
 * 如社区协调员，管理所有社区相关操作
 */
export class CommunityApi {
  
  /**
   * 获取帖子列表
   * 如查看社区的热门话题
   */
  static getPosts(params?: PostQueryParams): Promise<ApiResponse<PageResponse<CommunityPost>>> {
    return request.get('/community/posts', params)
  }
  
  /**
   * 创建新帖子
   * 如在社区发布新的讨论话题
   */
  static createPost(postData: CreatePostRequest): Promise<ApiResponse<CommunityPost>> {
    return request.post('/community/posts', postData)
  }
  
  /**
   * 获取帖子详情
   * 如查看具体讨论帖的详细内容
   */
  static getPostDetail(postId: number): Promise<ApiResponse<CommunityPost>> {
    return request.get(`/community/posts/${postId}`)
  }
  
  /**
   * 删除帖子
   * 如清理不合适的讨论内容
   */
  static deletePost(postId: number): Promise<ApiResponse<void>> {
    return request.delete(`/community/posts/${postId}`)
  }
  
  /**
   * 获取用户列表
   * 如查看社区成员列表
   */
  static getUsers(params?: UserQueryParams): Promise<ApiResponse<PageResponse<CommunityUser>>> {
    return request.get('/community/users', params)
  }
  
  /**
   * 获取用户详情
   * 如查看特定社区成员的信息
   */
  static getUserDetail(userId: number): Promise<ApiResponse<CommunityUser>> {
    return request.get(`/community/users/${userId}`)
  }
  
  /**
   * 禁用/启用用户
   * 如管理社区成员的权限状态
   */
  static toggleUserStatus(userId: number, status: 'ACTIVE' | 'INACTIVE'): Promise<ApiResponse<CommunityUser>> {
    return request.post(`/community/users/${userId}/status`, { status })
  }
  
  /**
   * 获取社区统计信息
   * 如查看社区的运营数据
   */
  static getStatistics(): Promise<ApiResponse<CommunityStats>> {
    return request.get('/community/statistics')
  }
  
  /**
   * 获取帖子回复列表
   * 如查看讨论帖下的所有回复
   */
  static getPostReplies(postId: number, params?: {
    page?: number
    size?: number
  }): Promise<ApiResponse<PageResponse<CommunityReply>>> {
    return request.get(`/community/posts/${postId}/replies`, params)
  }
  
  /**
   * 创建回复
   * 如在讨论帖下发表回复
   */
  static createReply(postId: number, replyData: {
    userId: number
    content: string
    parentId?: number
  }): Promise<ApiResponse<CommunityReply>> {
    return request.post(`/community/posts/${postId}/replies`, replyData)
  }
  
  /**
   * 点赞帖子
   * 如为有价值的讨论帖点赞
   */
  static likePost(postId: number, userId: number): Promise<ApiResponse<boolean>> {
    return request.post(`/community/posts/${postId}/like`, { userId })
  }
  
  /**
   * 收藏帖子
   * 如收藏感兴趣的讨论帖
   */
  static favoritePost(postId: number, userId: number): Promise<ApiResponse<boolean>> {
    return request.post(`/community/posts/${postId}/favorite`, { userId })
  }
}