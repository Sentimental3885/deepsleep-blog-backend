package com.sentiexception.auth.service;

import com.sentiexception.auth.dto.LogOutRequest;
import com.sentiexception.auth.dto.RefreshTokenRequest;
import com.sentiexception.auth.dto.UPLoginRequest;
import com.sentiexception.auth.dto.UPRegisterRequest;
import com.sentiexception.auth.vo.AuthResponse;

public interface AuthService {
    AuthResponse register(UPRegisterRequest UPRegisterRequest);

    AuthResponse login(UPLoginRequest UPLoginRequest);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(LogOutRequest request);

    void logoutAll(LogOutRequest request);

}
