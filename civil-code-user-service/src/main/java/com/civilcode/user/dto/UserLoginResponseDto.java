package com.civilcode.user.dto;

import lombok.Data;

@Data
public class UserLoginResponseDto {
    private String token;
    private String refreshToken;
    private UserDto user;
    private long expiresIn;
}
