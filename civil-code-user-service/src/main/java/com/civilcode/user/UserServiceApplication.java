package com.civilcode.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 用户服务启动类
 * 如法律主体般独立而完整，承载着用户权利的神圣使命
 */
@SpringBootApplication(scanBasePackages = {"com.civilcode.user", "com.civilcode.common"})
@EnableDiscoveryClient
public class UserServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println("""
            
            ⚖️ 民法典生活游戏- 用户服务启动成功 ⚖️
            
            🏛️用户权利，神圣不可侵犯
            🤝 服务承诺，如山般厚重
            💡技术实现，如水般流畅
            
            服务端口: 8081
            服务状态: 运行中
            
            """);
    }
}
