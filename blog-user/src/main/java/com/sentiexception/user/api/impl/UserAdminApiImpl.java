package com.sentiexception.user.api.impl;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.page.PageResult;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.user.api.UserAdminApi;
import com.sentiexception.user.api.model.AdminUserListItem;
import com.sentiexception.user.api.model.AdminUserPageQuery;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;
import com.sentiexception.user.dto.AdminUserListItemRow;
import com.sentiexception.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserAdminApiImpl implements UserAdminApi {

    private final UserMapper userMapper;
    private final FileStorage fileStorage;

    @Override
    public PageResult<AdminUserListItem> pageUsers(AdminUserPageQuery query) {
        Long total = userMapper.countAdminUsers(query.keyword(), query.role(), query.status());
        List<AdminUserListItemRow> rows = userMapper.selectAdminUserPage(
                query.keyword(),
                query.role(),
                query.status(),
                query.offset(),
                query.size()
        );

        List<AdminUserListItem> records = rows.stream()
                .map(this::toAdminUserListItem)
                .toList();
        boolean hasNext = (long) query.offset() + records.size() < total;

        return new PageResult<>(records, total, query.page(), query.size(), hasNext);
    }

    @Override
    public void banUser(Long operatorId, Long targetUserId) {
        if (operatorId.equals(targetUserId)) {
            throw new BizException(BizCode.USER_CANNOT_BAN_SELF);
        }

        User targetUser = loadUser(targetUserId);
        if (targetUser.getStatus() == UserStatus.DELETED) {
            throw new BizException(BizCode.USER_ALREADY_DELETED);
        }
        if (targetUser.getStatus() == UserStatus.BANNED) {
            throw new BizException(BizCode.USER_ALREADY_BANNED);
        }
        if (targetUser.getRole() == UserRole.ADMIN) {
            throw new BizException(BizCode.USER_CANNOT_BAN_ADMIN);
        }

        int updated = userMapper.updateStatusAndIncreaseTokenVersion(
                targetUserId,
                UserStatus.NORMAL.getCode(),
                UserStatus.BANNED.getCode()
        );
        if (updated <= 0) {
            throw new BizException(BizCode.USER_ALREADY_BANNED);
        }
    }

    @Override
    public void unbanUser(Long targetUserId) {
        User targetUser = loadUser(targetUserId);
        if (targetUser.getStatus() == UserStatus.DELETED) {
            throw new BizException(BizCode.USER_ALREADY_DELETED);
        }
        if (targetUser.getStatus() != UserStatus.BANNED) {
            throw new BizException(BizCode.USER_NOT_BANNED);
        }

        int updated = userMapper.updateStatusAndIncreaseTokenVersion(
                targetUserId,
                UserStatus.BANNED.getCode(),
                UserStatus.NORMAL.getCode()
        );
        if (updated <= 0) {
            throw new BizException(BizCode.USER_NOT_BANNED);
        }
    }

    private AdminUserListItem toAdminUserListItem(AdminUserListItemRow row) {
        String avatarUrl = row.avatarKey() == null ? null : fileStorage.getUrl(row.avatarKey());
        return new AdminUserListItem(
                row.id(),
                row.username(),
                row.nickname(),
                avatarUrl,
                row.role(),
                row.status(),
                row.articleCount(),
                row.commentCount(),
                row.createdAt(),
                row.lastLoginAt()
        );
    }

    private User loadUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(BizCode.USER_NOT_FOUND);
        }
        return user;
    }
}
