package com.sentiexception.content.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.content.article.domain.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
