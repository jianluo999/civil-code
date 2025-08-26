package com.civilcode.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 学习服务启动类
 * 如智慧的导师，记录每一个学习者的成长足迹
 * 让知识的传承如春风化雨般润物无声
 */
@SpringBootApplication(scanBasePackages = {"com.civilcode.learning", "com.civilcode.common"})
@EnableDiscoveryClient
public class LearningServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LearningServiceApplication.class, args);
        System.out.println("""
            
            📈 民法典生活游戏 - 学习服务启动成功 📈
            
            🎓 学而时习，不亦说乎
            📊 进度追踪，成长可见
            🏆 成就系统，激励前行
            💪 个性推荐，因材施教
            
            服务端口: 8084
            服务状态: 运行中
            
            """);
    }
}