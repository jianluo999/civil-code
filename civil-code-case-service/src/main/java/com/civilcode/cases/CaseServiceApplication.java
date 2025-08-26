package com.civilcode.cases;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 案例服务启动类
 * 如智慧的图书馆管理员，守护着法律知识的宝库
 * 每一个案例都是历史的见证，智慧的结晶
 */
@SpringBootApplication(scanBasePackages = {"com.civilcode.cases", "com.civilcode.common"})
@EnableDiscoveryClient
public class CaseServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CaseServiceApplication.class, args);
        System.out.println("""
            
            📚 民法典生活游戏 - 案例服务启动成功 📚
            
            ⚖️ 千年判例，智慧如海
            📖 真实案例，启迪人心
            🔍 智能检索，精准匹配
            💡 法理分析，深入浅出
            
            服务端口: 8083
            服务状态: 运行中
            
            """);
    }
}