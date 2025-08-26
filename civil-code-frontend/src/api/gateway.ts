/**
 * 网关服务API - 数字化正义的入口守护
 * 如法院大门的守卫，确保每个请求都经过合法验证
 */

import { request, ApiResponse } from './index'

// 网关相关类型定义
export interface GatewayHealth {
  status: string
  timestamp: string
  gateway: string
  version: string
  description: string
}

export interface RouteInfo {
  id: string
  uri: string
  predicates: string[]
  filters: string[]
}

export interface RoutesResponse {
  routes: RouteInfo[]
  count: number
  timestamp: string
}

export interface GatewayStats {
  uptime: string
  timestamp: string
  message: string
}

/**
 * 网关API服务类
 * 如网络守卫，管理所有网关相关操作
 */
export class GatewayApi {
  
  /**
   * 获取网关健康状态
   * 如检查法院大门是否正常运行
   */
  static getHealth(): Promise<ApiResponse<GatewayHealth>> {
    return request.get('/gateway/health')
  }
  
  /**
   * 获取路由信息
   * 如查看法院的管辖范围
   */
  static getRoutes(): Promise<ApiResponse<RoutesResponse>> {
    return request.get('/gateway/routes')
  }
  
  /**
   * 获取网关统计信息
   * 如获取法院的工作统计
   */
  static getStats(): Promise<ApiResponse<GatewayStats>> {
    return request.get('/gateway/stats')
  }
}