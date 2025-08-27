/**
 * API 服务配置 - 法律世界的数字桥梁
 * 如法官与当事人之间的沟通使者，确保信息的准确传递
 */

import axios, { AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage, ElLoading } from 'element-plus'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 60000, // 60秒超时
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 如法庭书记员，记录每一次法律交流
api.interceptors.request.use(
  (config) => {
    // 添加认证token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    // 添加时间戳防止缓存
    if (config.method === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now()
      }
    }
    
    // 添加loading效果
    if (config.loading !== false) {
      config.loadingInstance = ElLoading.service({
        text: '正在处理请求...',
        background: 'rgba(0, 0, 0, 0.7)'
      })
    }
    
    console.log('🚀 API Request:', config.method?.toUpperCase(), config.url)
    return config
  },
  (error) => {
    ElMessage.error('请求配置错误')
    return Promise.reject(error)
  }
)

// 响应拦截器 - 如法官的最终裁决，统一处理所有响应
api.interceptors.response.use(
  (response: AxiosResponse) => {
    // 关闭loading
    if (response.config.loadingInstance) {
      response.config.loadingInstance.close()
    }
    
    console.log('✅ API Response:', response.status, response.config.url)
    
    // 检查业务状态码
    if (response.data.code !== undefined) {
      if (response.data.code === 200 || response.data.success === true) {
        return response.data
      } else {
        ElMessage.error(response.data.message || '请求失败')
        return Promise.reject(new Error(response.data.message || '请求失败'))
      }
    }
    
    return response.data
  },
  (error) => {
    // 关闭loading
    if (error.config?.loadingInstance) {
      error.config.loadingInstance.close()
    }
    
    console.error('❌ API Error:', error.response?.status, error.config?.url, error.message)
    
    // 统一错误处理
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          ElMessage.error('未授权，请重新登录')
          // 可以在这里跳转到登录页
          break
        case 403:
          ElMessage.error('权限不足')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(data?.message || `请求失败 (${status})`)
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请重试')
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    
    return Promise.reject(error)
  }
)

// 扩展 AxiosRequestConfig 类型
declare module 'axios' {
  interface AxiosRequestConfig {
    loading?: boolean
    loadingInstance?: any
  }
}

export default api

// 导出 apiClient 别名以保持兼容性
export const apiClient = api

// 通用请求方法
export const request = {
  get<T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return api.get(url, { params, ...config })
  },
  
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return api.post(url, data, config)
  },
  
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return api.put(url, data, config)
  },
  
  patch<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return api.patch(url, data, config)
  },
  
  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<T> {
    return api.delete(url, config)
  },
  
  upload<T = any>(url: string, file: File, config?: AxiosRequestConfig): Promise<T> {
    const formData = new FormData()
    formData.append('file', file)
    return api.post(url, formData, {
      ...config,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}

// 导出各服务的API类
export { UserApi } from './user'
export { ScenarioApi } from './scenario'
export { CaseApi } from './case'
export { LearningApi } from './learning'
export { LegalApi } from './legal'
export { GatewayApi } from './gateway'
export { CommunityApi } from './community'

// API 响应基础类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  success: boolean
  timestamp: number
}

// 分页响应类型
export interface PageResponse<T = any> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}