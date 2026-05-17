package com.sentiexception.admin.service;

import com.sentiexception.admin.dto.AdminUserPageQueryParam;
import com.sentiexception.admin.vo.AdminUserListItemVO;
import com.sentiexception.admin.vo.OverviewVO;
import com.sentiexception.common.page.PageResult;
import jakarta.servlet.http.HttpServletRequest;

public interface AdminService {
    OverviewVO overview();

    PageResult<AdminUserListItemVO> listUsers(AdminUserPageQueryParam queryParam);

    void banUser(Long userId, String reason, HttpServletRequest request);

    void unbanUser(Long userId, HttpServletRequest request);
}
