package com.civilcode.gateway.controller;

import com.civilcode.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 熔断降级控制器
 * 如法律的兜底条款般提供最后的保障
 * 当服务不可用时，给用户以温暖的回应
 */
@Slf4j
@RestController
public class FallbackController {
    
    /**
     * 用户服务降级
     * 如民事权利的最后保障
     */
    @RequestMapping("/fallback/user")
    public Result<String> userFallback() {
        log.warn("用户服务熔断降级");
        return Result.error("用户服务暂时不可用，请稍后重试。如法律保护般，我们正在努力恢复服务。");
    }
    
    /**
     * 场景服务降级
     * 如生活场景的应急预案
     */
    @RequestMapping("/fallback/scenario")
    public Result<String> scenarioFallback() {
        log.warn("场景服务熔断降级");
        return Result.error("场景服务暂时不可用，请稍后重试。生活的法律场景将很快回归。");
    }
    
    /**
     * 案例服务降级
     * 如判例库的临时关闭
     */
    @RequestMapping("/fallback/case")
    public Result<String> caseFallback() {
        log.warn("案例服务熔断降级");
        return Result.error("案例服务暂时不可用，请稍后重试。法律智慧的宝库正在维护中。");
    }
    
    /**
     * 学习服务降级
     * 如知识传承的暂停
     */
    @RequestMapping("/fallback/learning")
    public Result<String> learningFallback() {
        log.warn("学习服务熔断降级");
        return Result.error("学习服务暂时不可用，请稍后重试。知识的传承永不停歇。");
    }
    
    /**
     * 社区服务降级
     * 如社会交往的临时中断
     */
    @RequestMapping("/fallback/community")
    public Result<String> communityFallback() {
        log.warn("社区服务熔断降级");
        return Result.error("社区服务暂时不可用，请稍后重试。法律社区的温暖很快回归。");
    }
    
    /**
     * 法律服务降级
     * 如法理权威的暂时缺席
     */
    @RequestMapping("/fallback/legal")
    public Result<String> legalFallback() {
        log.warn("法律服务熔断降级");
        return Result.error("法律服务暂时不可用，请稍后重试。正义的光芒永远闪耀。");
    }
    
    /**
     * AI服务降级
     * 如智慧助手的短暂休息
     */
    @RequestMapping("/fallback/ai")
    public Result<String> aiFallback() {
        log.warn("AI服务熔断降级");
        return Result.error("AI服务暂时不可用，请稍后重试。人工智能的法律助手正在学习中。");
    }
    
    /**
     * 通用降级处理
     * 如法律的一般性条款
     */
    @RequestMapping("/fallback/default")
    public Result<String> defaultFallback() {
        log.warn("服务熔断降级 - 通用处理");
        return Result.error("服务暂时不可用，请稍后重试。如法律的公正般，我们承诺为您提供最好的服务。");
    }
}