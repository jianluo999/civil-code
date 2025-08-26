package com.civilcode.scenario.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 选择请求DTO
 * 如当事人的法律行为申请，记录用户在场景中的选择意图
 */
@Data
public class ChoiceRequestDto {
    
    /**
     * 选择项ID
     */
    @NotNull(message = "选择项ID不能为空")
    private String choiceId;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 选择时间戳
     */
    private Long timestamp;
    
    /**
     * 用户输入的额外数据
     */
    private Map<String, Object> userData;
    
    /**
     * 选择理由（可选）
     */
    private String reason;
    
    /**
     * 是否使用了提示
     */
    private Boolean usedHint = false;
    
    /**
     * 思考时间（秒）
     */
    private Integer thinkingTime;
    
    /**
     * 客户端信息
     */
    private Map<String, Object> clientInfo;
}