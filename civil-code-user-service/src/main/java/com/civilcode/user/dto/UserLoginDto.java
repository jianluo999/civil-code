package com.civilcode.user.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 用户登录DTO
 * 如身份验证般严格的凭证检查
 */
@Data
public class UserLoginDto {
    
    /**
     * 登录标识 - 可以是用户名、邮箱或手机号
     * 如身份证号般的唯一标识
     */
    @NotBlank(message = "登录标识不能为空")
    @Size(max = 50, message = "登录标识长度不能超过50个字符")
    private String identifier;
    
    /**
     * 密码 - 如钥匙般重要的凭证
     */
    @NotBlank(message = "密码不能为空")
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;
    
    /**
     * 验证码 - 如安全印章的验证
     */
    private String captcha;
    
    /**
     * 验证码会话ID
     */
    private String captchaId;
    
    /**
     * 是否记住登录状态
     * 如长期居住证般的持久凭证
     */
    private Boolean rememberMe = false;
    
    /**
     * 登录设备信息
     */
    private String deviceInfo;
    
    /**
     * 登录IP地址
     */
    private String loginIp;
}
