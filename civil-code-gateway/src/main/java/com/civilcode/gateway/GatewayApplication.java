package com.civilcode.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关启动类
 * 如法院大门般庄严，统一管理所有服务的入口
 * 在这里，每一个请求都将接受正义的审判
 */
@SpringBootApplication(scanBasePackages = {"com.civilcode.gateway", "com.civilcode.common"})
@org.springframework.context.annotation.ComponentScan(
    basePackages = {"com.civilcode.gateway", "com.civilcode.common"},
    excludeFilters = {
        @org.springframework.context.annotation.ComponentScan.Filter(
            type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
            classes = {com.civilcode.common.exception.GlobalExceptionHandler.class}
        )
    }
)
@EnableDiscoveryClient
public class GatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println("""
            
            ⚖️ 民法典生活游戏 - API网关启动成功 ⚖️
            
            🏛️ 正义之门已开启
            🛡️ 守护每一个请求
            ⚡ 路由如光般迅速
            🔒 安全如山般稳固
            
            网关端口: 8080
            服务状态: 运行中
            
            """);
    }
}