package com.sentiexception.user.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.user.api.UserRegisterApi;
import com.sentiexception.user.api.model.RegisterUserCommand;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.api.model.UserTokenInfo;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.entity.UserProfile;
import com.sentiexception.user.domain.enums.Gender;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;
import com.sentiexception.user.mapper.UserMapper;
import com.sentiexception.user.mapper.UserProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserRegisterApiImpl implements UserRegisterApi {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final PasswordEncoder passwordEncoder;

    private static final String DEFAULT_AVATAR_URL = "";
    private static final String DEFAULT_BIOGRAPHY = "这个人很懒，什么都没有留下呢~";

    @Override
    @Transactional
    public UserTokenInfo register(RegisterUserCommand command) {

        checkUsernameAvailable(command.username());

        String passwordHash = passwordEncoder.encode(command.password());

        User newUser = User.builder()
                .username(command.username())
                .passwordHash(passwordHash)
                .role(UserRole.USER)
                .status(UserStatus.NORMAL)
                .build();
        userMapper.insert(newUser);

        UserProfile newProfile = UserProfile.builder()
                .userId(newUser.getId())
                .nickname(command.username())
                .avatarUrl(DEFAULT_AVATAR_URL)
                .bio(DEFAULT_BIOGRAPHY)
                .gender(Gender.UNKNOWN)
                .build();
        userProfileMapper.insert(newProfile);

        return UserTokenInfo.of(newUser);
    }

    @Override
    public void checkUsernameAvailable(String username) {
        boolean exists = userMapper.exists(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );

        if (exists) {
            throw new BizException(BizCode.USERNAME_HAS_EXIST);
        }
    }
}
