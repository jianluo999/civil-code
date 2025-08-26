/**
 * 通用API相关类型定义 - 如法律条文般规范统一
 */

// 通用API响应结构
export interface ApiResponse<T = any> {
  success: boolean
  code: number
  message: string
  data: T
  timestamp: number
  requestId?: string
}

// 分页响应结构
export interface PageResponse<T = any> {
  content: T[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
  numberOfElements: number
  hasNext: boolean
  hasPrevious: boolean
}

// 分页请求参数
export interface PageRequest {
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

// 错误响应
export interface ErrorResponse {
  success: false
  code: number
  message: string
  details?: string
  errors?: ValidationError[]
  timestamp: number
  path?: string
  method?: string
  requestId?: string
}

// 验证错误
export interface ValidationError {
  field: string
  message: string
  rejectedValue?: any
  code?: string
}

// 文件上传响应
export interface FileUploadResponse {
  success: boolean
  fileId: string
  fileName: string
  originalName: string
  fileSize: number
  contentType: string
  url: string
  uploadTime: string
}

// 批量操作响应
export interface BatchOperationResponse<T = any> {
  success: boolean
  total: number
  successCount: number
  failureCount: number
  results: Array<{
    id: string | number
    success: boolean
    data?: T
    error?: string
  }>
  summary: string
}

// 统计数据响应
export interface StatisticsResponse {
  period: string
  startDate: string
  endDate: string
  metrics: Record<string, number>
  trends: Array<{
    date: string
    value: number
    label?: string
  }>
  comparisons?: Array<{
    period: string
    value: number
    change: number
    changePercent: number
  }>
}

// 搜索响应
export interface SearchResponse<T = any> {
  query: string
  total: number
  took: number
  results: T[]
  aggregations?: Record<string, any>
  suggestions?: string[]
  facets?: SearchFacet[]
}

// 搜索过滤器
export interface SearchFacet {
  field: string
  name: string
  buckets: Array<{
    key: string
    count: number
    selected?: boolean
  }>
}

// 导出响应
export interface ExportResponse {
  taskId: string
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  fileUrl?: string
  fileName?: string
  fileSize?: number
  progress?: number
  estimatedTime?: number
  createTime: string
  completeTime?: string
  errorMessage?: string
}

// WebSocket消息
export interface WebSocketMessage<T = any> {
  type: string
  event: string
  data: T
  timestamp: number
  requestId?: string
  userId?: number
}

// 系统配置响应
export interface SystemConfigResponse {
  version: string
  environment: string
  features: Record<string, boolean>
  limits: {
    maxFileSize: number
    maxUploadCount: number
    sessionTimeout: number
    requestTimeout: number
  }
  settings: Record<string, any>
  maintenance?: {
    enabled: boolean
    startTime?: string
    endTime?: string
    message?: string
  }
}

// 健康检查响应
export interface HealthCheckResponse {
  status: 'UP' | 'DOWN' | 'OUT_OF_SERVICE' | 'UNKNOWN'
  components: Record<string, {
    status: string
    details?: Record<string, any>
  }>
  timestamp: number
}

// 缓存响应
export interface CacheResponse<T = any> {
  hit: boolean
  key: string
  data: T
  ttl?: number
  timestamp: number
}

// 队列任务响应
export interface TaskResponse {
  taskId: string
  status: 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED' | 'CANCELLED'
  type: string
  priority: number
  progress: number
  result?: any
  error?: string
  createTime: string
  startTime?: string
  endTime?: string
  estimatedTime?: number
  retryCount: number
  maxRetries: number
}

// 通知响应
export interface NotificationResponse {
  id: string
  type: 'INFO' | 'SUCCESS' | 'WARNING' | 'ERROR'
  title: string
  content: string
  userId: number
  isRead: boolean
  data?: Record<string, any>
  createTime: string
  readTime?: string
  expireTime?: string
}

// 权限检查响应
export interface PermissionCheckResponse {
  hasPermission: boolean
  permissions: string[]
  deniedPermissions: string[]
  resource: string
  action: string
  reason?: string
}

// 审计日志响应
export interface AuditLogResponse {
  id: string
  userId: number
  username: string
  action: string
  resource: string
  resourceId?: string
  method: string
  path: string
  ip: string
  userAgent: string
  status: number
  duration: number
  timestamp: string
  details?: Record<string, any>
}

// HTTP状态码枚举
export enum HttpStatus {
  OK = 200,
  CREATED = 201,
  NO_CONTENT = 204,
  BAD_REQUEST = 400,
  UNAUTHORIZED = 401,
  FORBIDDEN = 403,
  NOT_FOUND = 404,
  METHOD_NOT_ALLOWED = 405,
  CONFLICT = 409,
  UNPROCESSABLE_ENTITY = 422,
  TOO_MANY_REQUESTS = 429,
  INTERNAL_SERVER_ERROR = 500,
  BAD_GATEWAY = 502,
  SERVICE_UNAVAILABLE = 503,
  GATEWAY_TIMEOUT = 504
}

// 业务错误码枚举
export enum BusinessErrorCode {
  // 用户相关错误
  USER_NOT_FOUND = 1001,
  USER_ALREADY_EXISTS = 1002,
  INVALID_CREDENTIALS = 1003,
  ACCOUNT_LOCKED = 1004,
  ACCOUNT_DISABLED = 1005,
  
  // 权限相关错误
  PERMISSION_DENIED = 2001,
  ROLE_NOT_FOUND = 2002,
  INVALID_TOKEN = 2003,
  TOKEN_EXPIRED = 2004,
  
  // 业务逻辑错误
  SCENARIO_NOT_FOUND = 3001,
  CASE_NOT_FOUND = 3002,
  SESSION_NOT_FOUND = 3003,
  INVALID_CHOICE = 3004,
  
  // 社区服务错误
  POST_NOT_FOUND = 4001,
  POST_DELETED = 4002,
  USER_BANNED = 4003,
  
  // 网关服务错误
  GATEWAY_UNAVAILABLE = 5001,
  ROUTE_NOT_FOUND = 5002,
  
  // 文件相关错误
  FILE_TOO_LARGE = 6001,
  FILE_TYPE_NOT_SUPPORTED = 6002,
  FILE_UPLOAD_FAILED = 6003,
  FILE_NOT_FOUND = 6004,
  
  // 系统错误
  DATABASE_ERROR = 7001,
  EXTERNAL_SERVICE_ERROR = 7002,
  RATE_LIMIT_EXCEEDED = 7003,
  MAINTENANCE_MODE = 7004
}