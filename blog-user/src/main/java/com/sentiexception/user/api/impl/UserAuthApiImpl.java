package com.sentiexception.user.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserAuthApiImpl implements UserAuthApi {

    private final UserMapper userMapper;

    @Override
    public Optional<UserAuthInfo> loadTokenById(Long userId) {
        User user = userMapper.selectById(userId);

        return Optional.ofNullable(user)
                .map(UserAuthInfo::of);
    }

    @Override
    public Optional<UserAuthInfo> loadByUsername(String username) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );

        return Optional.ofNullable(user)
                .map(UserAuthInfo::of);
    }
}
