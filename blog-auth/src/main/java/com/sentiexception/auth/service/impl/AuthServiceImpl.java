package com.sentiexception.auth.service.impl;

import com.sentiexception.auth.dto.UPLoginRequest;
import com.sentiexception.auth.dto.UPRegisterRequest;
import com.sentiexception.auth.service.AuthService;
import com.sentiexception.auth.vo.AuthResponse;
import com.sentiexception.user.api.UserRegisterApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.api.model.UserTokenInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRegisterApi userRegisterApi;

    @Override
    public AuthResponse register(UPRegisterRequest UPRegisterRequest) {
        UserTokenInfo tokenInfo =
                userRegisterApi.register(UPRegisterRequest.toRegisterCommand());


    }

    @Override
    public AuthResponse login(UPLoginRequest UPLoginRequest) {
        return null;
    }


}
