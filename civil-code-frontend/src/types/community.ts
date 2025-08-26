/**
 * 社区服务相关类型定义 - 如社区规章般规范明确
 */

// 社区帖子类型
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

// 社区用户类型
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

// 社区回复类型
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

// 社区统计数据类型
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

// 创建帖子请求类型
export interface CreatePostRequest {
  userId: number
  title: string
  content: string
  postType: 'QUESTION' | 'SHARING' | 'DISCUSSION'
  category: string
  tags: string[]
}

// 帖子查询参数类型
export interface PostQueryParams {
  category?: string
  postType?: string
  keyword?: string
  page?: number
  size?: number
}

// 用户查询参数类型
export interface UserQueryParams {
  keyword?: string
  status?: string
  page?: number
  size?: number
}

// 社区相关枚举类型
export enum PostType {
  QUESTION = 'QUESTION',
  SHARING = 'SHARING',
  DISCUSSION = 'DISCUSSION'
}

export enum PostStatus {
  PUBLISHED = 'PUBLISHED',
  DRAFT = 'DRAFT',
  DELETED = 'DELETED'
}

export enum UserStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  BANNED = 'BANNED'
}

export enum ReplyType {
  COMMENT = 'COMMENT',
  REPLY = 'REPLY'
}