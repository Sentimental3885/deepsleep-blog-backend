package com.sentiexception.content.tag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.content.tag.domain.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}
