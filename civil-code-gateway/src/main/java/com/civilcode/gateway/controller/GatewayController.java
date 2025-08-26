package com.civilcode.gateway.controller;

import com.civilcode.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网关管理控制器
 * 如法院管理员般监控整个系统的运行状态
 */
@Slf4j
@RestController
@RequestMapping("/gateway")
public class GatewayController {
    
    @Autowired
    private RouteLocator routeLocator;
    
    /**
     * 获取网关健康状态
     * 如法院的运行状态报告
     */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("gateway", "民法典生活游戏API网关");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("description", "如法院大门般守护着每一个请求的正义通道");
        
        return Result.success("网关运行正常", healthInfo);
    }
    
    /**
     * 获取路由信息
     * 如法院的管辖范围说明
     */
    @GetMapping("/routes")
    public Result<Map<String, Object>> routes() {
        Map<String, Object> routeInfo = new HashMap<>();
        
        // 获取所有路由
        var routes = routeLocator.getRoutes()
            .collectList()
            .block();
        
        if (routes != null) {
            var routeList = routes.stream()
                .map(route -> {
                    Map<String, Object> routeMap = new HashMap<>();
                    routeMap.put("id", route.getId());
                    routeMap.put("uri", route.getUri().toString());
                    routeMap.put("predicates", route.getPredicate().toString());
                    routeMap.put("filters", route.getFilters().stream()
                        .map(filter -> filter.getClass().getSimpleName())
                        .collect(Collectors.toList()));
                    return routeMap;
                })
                .collect(Collectors.toList());
            
            routeInfo.put("routes", routeList);
            routeInfo.put("count", routeList.size());
        }
        
        routeInfo.put("timestamp", LocalDateTime.now());
        
        return Result.success("路由信息获取成功", routeInfo);
    }
    
    /**
     * 获取网关统计信息
     * 如法院的工作统计报告
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 这里可以添加更多统计信息
        stats.put("uptime", getUptime());
        stats.put("timestamp", LocalDateTime.now());
        stats.put("message", "网关如正义天平般平衡着每一个请求");
        
        return Result.success("统计信息获取成功", stats);
    }
    
    /**
     * 获取系统运行时间
     * 如法院的开庭时长
     */
    private String getUptime() {
        long uptimeMillis = System.currentTimeMillis() - getStartTime();
        long seconds = uptimeMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        return String.format("%d天 %d小时 %d分钟 %d秒", 
            days, hours % 24, minutes % 60, seconds % 60);
    }
    
    /**
     * 获取启动时间（简化实现）
     */
    private long getStartTime() {
        // 这里应该记录实际的启动时间，简化实现
        return System.currentTimeMillis() - 3600000; // 假设运行了1小时
    }
}