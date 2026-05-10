package com.sentiexception.auth.controller;

import com.sentiexception.auth.anno.AdminApi;
import com.sentiexception.auth.anno.PublicApi;
import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.common.result.Result;
import com.sentiexception.user.domain.enums.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ping")
public class PingController {

    @PublicApi
    @GetMapping("/public")
    public Result<Void> publicPing() {
        return Result.success(null, "public ping successfully");
    }

    @GetMapping("/auth")
    public Result<Void> authPing() {
        return Result.success(null, "auth ping successfully. Welcome, "
                + (CurrentUser.role() == UserRole.USER ? "USER" : "ADMIN") + " "
                + CurrentUser.id() + " !");
    }

    @AdminApi
    @GetMapping("/admin")
    public Result<Void> adminPing() {
        return Result.success(null, "admin ping successfully. Welcome, ADMIN " + CurrentUser.id() + " !");
    }
}
