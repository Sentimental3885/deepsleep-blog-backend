package com.sentiexception.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.sentiexception.user.domain.enums.Gender;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@TableName("user_profile")
public class UserProfile {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String nickname;
    private String avatarKey;
    private String backgroundImageKey;
    private String bio;
    private Gender gender;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
