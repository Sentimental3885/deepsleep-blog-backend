package com.sentiexception.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.user.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("select u.token_version from user u where id = #{userId}")
    Integer selectTokenVersionById(Long userId);
}
