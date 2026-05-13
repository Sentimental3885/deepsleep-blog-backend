package com.sentiexception.user.api;

import com.sentiexception.user.api.model.UserAuthInfo;

import java.util.Optional;

public interface UserAuthApi {

    Optional<UserAuthInfo> loadAuthInfoById(Long userId);

    Optional<UserAuthInfo> loadAuthInfoByUsername(String username);

    void incrTokenVersion(Long userId);

    Optional<Integer> getTokenVersion(Long userId);
}
