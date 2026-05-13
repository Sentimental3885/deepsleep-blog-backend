package com.sentiexception.auth.service.impl;

import com.sentiexception.auth.dto.LogOutRequest;
import com.sentiexception.auth.dto.RefreshTokenRequest;
import com.sentiexception.auth.dto.UPLoginRequest;
import com.sentiexception.auth.dto.UPRegisterRequest;
import com.sentiexception.auth.service.AuthService;
import com.sentiexception.auth.vo.AuthResponse;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.UserRegisterApi;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {


    private final UserRegisterApi userRegisterApi;
    private final UserAuthApi userAuthApi;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtils jwtTokenUtils;
    private final TokenRedisOperator redisOperator;

    @Override
    public AuthResponse register(UPRegisterRequest UPRegisterRequest) {
        JwtPayload jwtPayload =
                userRegisterApi.register(UPRegisterRequest.toRegisterCommand())
                        .toJwtPayload();

        String accessToken = jwtTokenUtils.generateAccessToken(jwtPayload);
        String refreshToken = jwtTokenUtils.generateRefreshToken();

        redisOperator.storeRefreshToken(jwtPayload.userId(), refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse login(UPLoginRequest UPLoginRequest) {
        JwtPayload jwtPayload =  userAuthApi.loadAuthInfoByUsername(UPLoginRequest.username())
                .map(info -> {
                    if (!info.isAvailable()) {
                        throw new BizException(BizCode.AUTH_USER_NOT_AVAILABLE);
                    }

                    if (passwordEncoder.matches(UPLoginRequest.password(), info.passwordHash())) {
                        return info.toJwtPayload();
                    } else throw new BizException(BizCode.LOGIN_BAD_CREDENTIAL);
                })
                .orElseThrow(() -> new BizException(BizCode.LOGIN_BAD_CREDENTIAL));

        String accessToken = jwtTokenUtils.generateAccessToken(jwtPayload);
        String refreshToken = jwtTokenUtils.generateRefreshToken();

        redisOperator.storeRefreshToken(jwtPayload.userId(), refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {

        Long userId = redisOperator.consumeRefreshToken(request.refreshToken());
        if (userId == null) {
            throw new BizException(BizCode.AUTH_INVALID_REFRESH_TOKEN);
        }

        JwtPayload jwtPayload = userAuthApi.loadAuthInfoById(userId)
                .map(info -> {
                    if (!info.isAvailable()) {
                        throw new BizException(BizCode.AUTH_USER_NOT_AVAILABLE);
                    }

                    return info.toJwtPayload();
                })
                .orElseThrow(() -> new BizException(BizCode.AUTH_INVALID_REFRESH_TOKEN));

        String accessToken = jwtTokenUtils.generateAccessToken(jwtPayload);
        String refreshToken = jwtTokenUtils.generateRefreshToken();

        redisOperator.storeRefreshToken(jwtPayload.userId(), refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public void logout(LogOutRequest request) {
        Long userId = redisOperator.consumeRefreshToken(request.refreshToken());
        if (userId == null) {
            throw new BizException(BizCode.AUTH_INVALID_REFRESH_TOKEN);
        }
    }

    @Override
    public void logoutAll(LogOutRequest request) {
        Long userId = redisOperator.consumeRefreshToken(request.refreshToken());
        if (userId == null) {
            throw new BizException(BizCode.AUTH_INVALID_REFRESH_TOKEN);
        }
        userAuthApi.incrTokenVersion(userId);
        redisOperator.deleteTokenVersionCache(userId);
    }


}
