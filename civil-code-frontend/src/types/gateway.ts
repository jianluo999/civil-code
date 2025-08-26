/**
 * 网关服务相关类型定义 - 如网络协议般精确规范
 */

// 网关健康状态类型
export interface GatewayHealth {
  status: string
  timestamp: string
  gateway: string
  version: string
  description: string
}

// 路由信息类型
export interface RouteInfo {
  id: string
  uri: string
  predicates: string[]
  filters: string[]
}

// 路由响应类型
export interface RoutesResponse {
  routes: RouteInfo[]
  count: number
  timestamp: string
}

// 网关统计信息类型
export interface GatewayStats {
  uptime: string
  timestamp: string
  message: string
}

// 网关配置类型
export interface GatewayConfig {
  id: string
  name: string
  uri: string
  predicates: PredicateConfig[]
  filters: FilterConfig[]
  order: number
  enabled: boolean
}

// 谓词配置类型
export interface PredicateConfig {
  name: string
  args: Record<string, string>
}

// 过滤器配置类型
export interface FilterConfig {
  name: string
  args: Record<string, string>
}

// 熔断器配置类型
export interface CircuitBreakerConfig {
  name: string
  failureRateThreshold: number
  waitDurationInOpenState: number
  permittedNumberOfCallsInHalfOpenState: number
}

// 限流配置类型
export interface RateLimiterConfig {
  replenishRate: number
  burstCapacity: number
  keyResolver: string
}

// 网关状态枚举
export enum GatewayStatus {
  UP = 'UP',
  DOWN = 'DOWN',
  OUT_OF_SERVICE = 'OUT_OF_SERVICE',
  UNKNOWN = 'UNKNOWN'
}

// 路由状态枚举
export enum RouteStatus {
  ENABLED = 'ENABLED',
  DISABLED = 'DISABLED'
}