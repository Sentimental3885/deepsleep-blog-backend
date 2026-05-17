package com.sentiexception.admin.controller;

import com.sentiexception.admin.service.AdminService;
import com.sentiexception.admin.vo.OverviewVO;
import com.sentiexception.common.result.Result;
import com.sentiexception.framework.security.anno.AdminApi;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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



}
