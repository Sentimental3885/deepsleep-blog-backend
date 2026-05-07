package com.sentiexception.user.api;

import com.sentiexception.user.api.model.UserAuthInfo;

import java.util.Optional;

public interface UserAuthApi {

    Optional<UserAuthInfo> loadTokenById(Long userId);

    Optional<UserAuthInfo> loadByUsername(String username);

    void incrTokenVersion(Long userId);

    Optional<Integer> getTokenVersion(Long userId);
}
