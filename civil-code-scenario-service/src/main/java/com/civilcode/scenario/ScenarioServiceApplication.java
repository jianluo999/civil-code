package com.civilcode.scenario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * 场景服务启动类
 * 如戏剧导演般精心编排每一个生活场景
 * 让法律在生活的舞台上生动演绎
 */
@SpringBootApplication(
    scanBasePackages = {"com.civilcode.scenario", "com.civilcode.common"},
    exclude = {DataSourceAutoConfiguration.class}
)
@EnableDiscoveryClient
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.civilcode.scenario.repository")
public class ScenarioServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ScenarioServiceApplication.class, args);
        System.out.println("""
            
            🎭 民法典生活游戏 - 场景服务启动成功 🎭
            
            🏠 生活场景，如诗如画
            ⚖️ 法律智慧，润物无声
            🎪 互动体验，寓教于乐
            ✨ 每个选择，都有深意
            
            服务端口: 8082
            服务状态: 运行中
            
            """);
    }
}