package com.sentiexception.admin.service.impl;

import com.sentiexception.admin.domain.entity.AdminOperationLog;
import com.sentiexception.admin.domain.enums.AdminOperationTarget;
import com.sentiexception.admin.domain.enums.AdminOperationType;
import com.sentiexception.admin.mapper.AdminMapper;
import com.sentiexception.admin.mapper.AdminOperationLogMapper;
import com.sentiexception.admin.dto.AdminUserPageQueryParam;
import com.sentiexception.admin.service.AdminService;
import com.sentiexception.admin.vo.AdminUserListItemVO;
import com.sentiexception.admin.vo.OverviewVO;
import com.sentiexception.common.page.PageResult;
import com.sentiexception.framework.security.context.CurrentUser;
import com.sentiexception.user.api.UserAdminApi;
import com.sentiexception.user.api.model.AdminUserListItem;
import com.sentiexception.user.api.model.AdminUserPageQuery;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final AdminOperationLogMapper adminOperationLogMapper;
    private final UserAdminApi userAdminApi;

    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final String REAL_IP_HEADER = "X-Real-IP";

    @Override
    public OverviewVO overview() {
        LocalDate today = LocalDate.now();

        return adminMapper.selectOverview(
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );
    }

    @Override
    public PageResult<AdminUserListItemVO> listUsers(AdminUserPageQueryParam queryParam) {
        PageResult<AdminUserListItem> page = userAdminApi.pageUsers(new AdminUserPageQuery(
                queryParam.keyword(),
                queryParam.role(),
                queryParam.status(),
                queryParam.page(),
                queryParam.size()
        ));

        List<AdminUserListItemVO> records = page.records().stream()
                .map(this::toAdminUserListItemVO)
                .toList();
        return new PageResult<>(records, page.total(), page.page(), page.size(), page.hasNext());
    }

    private AdminUserListItemVO toAdminUserListItemVO(AdminUserListItem item) {
        return new AdminUserListItemVO(
                item.id(),
                item.username(),
                item.nickname(),
                item.avatarUrl(),
                item.role(),
                item.status(),
                item.articleCount(),
                item.commentCount(),
                item.createdAt(),
                item.lastLoginAt()
        );
    }

    @Override
    @Transactional
    public void banUser(Long userId, String reason, HttpServletRequest request) {
        Long operatorId = CurrentUser.id();
        userAdminApi.banUser(operatorId, userId);
        recordUserOperation(operatorId, userId, AdminOperationType.BAN_USER, reason, request);
    }

    @Override
    @Transactional
    public void unbanUser(Long userId, HttpServletRequest request) {
        Long operatorId = CurrentUser.id();
        userAdminApi.unbanUser(userId);
        recordUserOperation(operatorId, userId, AdminOperationType.UNBAN_USER, null, request);
    }

    private void recordUserOperation(
            Long operatorId,
            Long targetId,
            AdminOperationType operationType,
            String reason,
            HttpServletRequest request
    ) {
        adminOperationLogMapper.insert(AdminOperationLog.builder()
                .operatorId(operatorId)
                .operationType(operationType)
                .targetType(AdminOperationTarget.USER.getCode())
                .targetId(targetId)
                .reason(reason)
                .ip(clientIp(request))
                .userAgent(request.getHeader("User-Agent"))
                .traceId(MDC.get(TRACE_ID_MDC_KEY))
                .createdAt(LocalDateTime.now())
                .build());
    }

    private String clientIp(HttpServletRequest request) {
        String realIp = request.getHeader(REAL_IP_HEADER);
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }

}
