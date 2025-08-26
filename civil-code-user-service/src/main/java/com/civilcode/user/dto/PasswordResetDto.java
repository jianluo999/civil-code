package com.civilcode.user.dto;

import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * 密码重置DTO
 * 如身份恢复申请，重新获得访问权限的请求
 */
@Data
public class PasswordResetDto {
    
    /**
     * 邮箱地址
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 验证码（可选，用于验证身份）
     */
    private String verificationCode;
    
    /**
     * 新密码（可选，某些重置流程中使用）
     */
    private String newPassword;
}
