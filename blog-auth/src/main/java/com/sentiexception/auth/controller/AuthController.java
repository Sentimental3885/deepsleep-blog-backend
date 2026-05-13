package com.sentiexception.auth.controller;

import com.sentiexception.auth.dto.LogOutRequest;
import com.sentiexception.auth.dto.RefreshTokenRequest;
import com.sentiexception.auth.dto.UPLoginRequest;
import com.sentiexception.auth.dto.UPRegisterRequest;
import com.sentiexception.auth.service.AuthService;
import com.sentiexception.auth.vo.AuthResponse;
import com.sentiexception.common.result.Result;
import com.sentiexception.framework.security.anno.PublicApi;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PublicApi
    @PostMapping("/register")
    public Result<AuthResponse> register(@Validated @RequestBody UPRegisterRequest request) {
        AuthResponse response = authService.register(request);
        return Result.success(response);
    }

    @PublicApi
    @PostMapping("/login")
    public Result<AuthResponse> login(@Validated @RequestBody UPLoginRequest request) {
        AuthResponse response = authService.login(request);
        return Result.success(response);
    }

    @PublicApi
    @PostMapping("/refresh")
    public Result<AuthResponse> refresh(@Validated @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return Result.success(response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@Validated @RequestBody LogOutRequest request) {
        authService.logout(request);
        return Result.ok();
    }

    @PostMapping("/logout-all")
    public Result<Void> logoutAll(@Validated @RequestBody LogOutRequest request) {
        authService.logoutAll(request);
        return Result.ok();
    }




}
