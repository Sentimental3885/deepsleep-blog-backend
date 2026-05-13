package com.sentiexception.user.dto;

import com.sentiexception.user.domain.enums.Gender;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @Size(max = 30, message = "昵称长度不能超过30")
        String nickname,

        @Size(max = 200, message = "个人简介长度不能超过200")
        String bio,

        Gender gender
) {}
