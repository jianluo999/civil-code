package com.civilcode.user.dto;

import lombok.Data;

import jakarta.validation.constraints.*;

/**
 * 用户注册DTO
 * 如新生儿出生登记般重要的身份建立
 */
@Data
public class UserRegisterDto {
    
    /**
     * 用户名 - 如姓名般重要的标识
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_\\u4e00-\\u9fa5]+$", message = "用户名只能包含字母、数字、下划线和中文字符")
    private String username;
    
    /**
     * 密码 - 如身份凭证般需要保护
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 50, message = "密码长度必须在8-50个字符之间")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$", 
             message = "密码必须包含至少一个大写字母、一个小写字母和一个数字")
    private String password;
    
    /**
     * 确认密码 - 如重要文件的副本确认
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 邮箱 - 现代通信的重要方式
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 手机号 - 联系的纽带
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    /**
     * 真实姓名 - 法律主体的真实身份
     */
    @Size(max = 20, message = "真实姓名长度不能超过20个字符")
    private String realName;
    
    /**
     * 年龄 - 影响民事行为能力的重要因素
     */
    @Min(value = 1, message = "年龄必须大于0")
    @Max(value = 150, message = "年龄不能超过150")
    private Integer age;
    
    /**
     * 职业 - 社会角色的体现
     */
    @Size(max = 50, message = "职业长度不能超过50个字符")
    private String occupation;
    
    /**
     * 验证码 - 如身份验证的印章
     */
    @NotBlank(message = "验证码不能为空")
    @Size(min = 4, max = 6, message = "验证码长度必须在4-6个字符之间")
    private String captcha;
    
    /**
     * 验证码会话ID
     */
    @NotBlank(message = "验证码会话ID不能为空")
    private String captchaId;
    
    /**
     * 是否同意用户协议
     */
    @AssertTrue(message = "必须同意用户协议")
    private Boolean agreeTerms;
    
    /**
     * 邀请码 - 可选的推荐机制
     */
    private String inviteCode;
    
    /**
     * 验证密码一致性
     */
    public boolean isPasswordMatch() {
        return password != null && password.equals(confirmPassword);
    }
}
