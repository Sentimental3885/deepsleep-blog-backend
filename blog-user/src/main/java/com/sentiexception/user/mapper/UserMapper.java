package com.sentiexception.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.dto.AdminUserListItemRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("select u.token_version from user u where id = #{userId}")
    Integer selectTokenVersionById(Long userId);

    Long countAdminUsers(
            @Param("keyword") String keyword,
            @Param("role") Integer role,
            @Param("status") Integer status
    );

    List<AdminUserListItemRow> selectAdminUserPage(
            @Param("keyword") String keyword,
            @Param("role") Integer role,
            @Param("status") Integer status,
            @Param("offset") Integer offset,
            @Param("size") Integer size
    );

    int updateStatusAndIncreaseTokenVersion(
            @Param("userId") Long userId,
            @Param("fromStatus") Integer fromStatus,
            @Param("toStatus") Integer toStatus
    );
}
