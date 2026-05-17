package com.sentiexception.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.admin.domain.entity.AdminOperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminOperationLogMapper extends BaseMapper<AdminOperationLog> {
}
