package com.civilcode.user.dto;

import com.civilcode.user.entity.User;
import lombok.Data;

@Data
public class UserUpdateDto {
    private String realName;
    private String nickname;
    private String avatarUrl;
    private User.Gender gender;
    private Integer age;
    private String occupation;
    private User.EducationLevel educationLevel;
}
