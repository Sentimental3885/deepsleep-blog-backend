package com.sentiexception.auth.controller;

import com.sentiexception.auth.dto.UPRegisterRequest;
import com.sentiexception.auth.service.AuthService;
import com.sentiexception.auth.vo.AuthResponse;
import com.sentiexception.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<AuthResponse> register(@Validated @RequestBody UPRegisterRequest request) {
        AuthResponse response = authService.register(request);
        return Result.success(response);
    }

    @PostMapping("/login")
    public Result<AuthResponse> login() {

    }


}
