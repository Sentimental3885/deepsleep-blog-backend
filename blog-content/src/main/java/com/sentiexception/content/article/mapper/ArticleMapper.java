package com.sentiexception.content.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.dto.MyArticleListItemRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    List<MyArticleListItemRow> selectMyArticleCursorPage(
            @Param("authorId") Long authorId,
            @Param("status") Integer status,
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("sort") Integer sort,
            @Param("lastSortValue") Long lastSortValue,
            @Param("lastId") Long lastId,
            @Param("limit") Integer limit
    );
}
