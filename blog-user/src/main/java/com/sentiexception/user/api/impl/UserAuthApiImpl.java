package com.sentiexception.user.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    @Transactional
    public void incrTokenVersion(Long userId) {
        userMapper.update(
                null,
                new LambdaUpdateWrapper<User>()
                        .eq(User::getId, userId)
                        .setIncrBy(User::getTokenVersion, 1)
        );
    }

    @Override
    public Optional<Integer> getTokenVersion(Long userId) {
        return Optional.ofNullable(
                userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .select(User::getTokenVersion)
                                .eq(User::getId, userId)
                )
        ).map(User::getTokenVersion);
    }


}
