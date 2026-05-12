package com.sentiexception.content.tag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.content.tag.domain.entity.ArticleTag;
import com.sentiexception.content.tag.dto.ArticleTagRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {

    List<ArticleTagRow> selectArticleTagsByArticleIds(@Param("articleIds") List<Long> articleIds);
}
