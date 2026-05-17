package com.sentiexception.user.api;

import com.sentiexception.common.page.PageResult;
import com.sentiexception.user.api.model.AdminUserListItem;
import com.sentiexception.user.api.model.AdminUserPageQuery;

public interface UserAdminApi {

    PageResult<AdminUserListItem> pageUsers(AdminUserPageQuery query);

    void banUser(Long operatorId, Long targetUserId);

    void unbanUser(Long targetUserId);
}
