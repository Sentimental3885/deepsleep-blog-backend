package com.sentiexception.admin.controller;

import com.sentiexception.admin.dto.AdminUserPageQueryParam;
import com.sentiexception.admin.dto.AdminUserBanRequest;
import com.sentiexception.admin.service.AdminService;
import com.sentiexception.admin.vo.AdminUserListItemVO;
import com.sentiexception.admin.vo.OverviewVO;
import com.sentiexception.common.page.PageResult;
import com.sentiexception.common.result.Result;
import com.sentiexception.framework.security.anno.AdminApi;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @AdminApi
    @GetMapping("/overview")
    public Result<OverviewVO> overview() {
        return Result.success(adminService.overview());
    }

    @AdminApi
    @GetMapping("/users")
    public Result<PageResult<AdminUserListItemVO>> adminListUsers(@Validated AdminUserPageQueryParam queryParam) {
        return Result.success(adminService.listUsers(queryParam));
    }

    @AdminApi
    @PostMapping("/users/{userId}/ban")
    public Result<Void> banUser(
            @PathVariable Long userId,
            @Validated @RequestBody AdminUserBanRequest request,
            HttpServletRequest servletRequest
    ) {
        adminService.banUser(userId, request.reason(), servletRequest);
        return Result.ok();
    }

    @AdminApi
    @DeleteMapping("/users/{userId}/ban")
    public Result<Void> unbanUser(
            @PathVariable Long userId,
            HttpServletRequest servletRequest
    ) {
        adminService.unbanUser(userId, servletRequest);
        return Result.ok();
    }

}
