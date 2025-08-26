package com.civilcode.legal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 法律服务启动类
 * 如法理的权威殿堂，承载着千年法律智慧
 * 知识图谱如星辰般闪耀，指引着正义的方向
 */
@SpringBootApplication(scanBasePackages = {"com.civilcode.legal", "com.civilcode.common"})
@EnableDiscoveryClient
public class LegalServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LegalServiceApplication.class, args);
        System.out.println("""
            
            ⚖️ 民法典生活游戏 - 法律服务启动成功 ⚖️
            
            📜 法条如星，指引方向
            🕸️ 知识图谱，纵横交错
            🔗 关联推理，智慧闪现
            💎 法理精华，璀璨夺目
            
            服务端口: 8085
            服务状态: 运行中
            
            """);
    }
}