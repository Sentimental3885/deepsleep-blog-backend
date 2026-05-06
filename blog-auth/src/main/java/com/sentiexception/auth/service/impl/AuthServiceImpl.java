package com.sentiexception.auth.service.impl;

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
        JwtPayload jwtPayload =  userAuthApi.loadByUsername(UPLoginRequest.username())
                .map(info -> {
                    if (passwordEncoder.matches(UPLoginRequest.password(), info.passwordHash())) {
                        return info.toJwtPayload();
                    } else throw new BizException(BizCode.BAD_CREDENTIAL);
                })
                .orElseThrow(() -> new BizException(BizCode.BAD_CREDENTIAL));

        String accessToken = jwtTokenUtils.generateAccessToken(jwtPayload);
        String refreshToken = jwtTokenUtils.generateRefreshToken();

        redisOperator.storeRefreshToken(jwtPayload.userId(), refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }




}
