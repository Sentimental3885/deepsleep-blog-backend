package com.sentiexception.content.article.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.dto.ArticleDetailRow;
import com.sentiexception.content.article.dto.MyArticleListItemRow;
import com.sentiexception.content.article.dto.PublicArticleListItemRow;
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

    List<PublicArticleListItemRow> selectPublicArticleCursorPage(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("tagId") Long tagId,
            @Param("authorId") Long authorId,
            @Param("sort") Integer sort,
            @Param("lastSortValue") Long lastSortValue,
            @Param("lastId") Long lastId,
            @Param("limit") Integer limit,
            @Param("currentUserId") Long currentUserId
    );

    ArticleDetailRow selectArticleDetailById(@Param("articleId") Long articleId);

    int increaseViewCount(@Param("articleId") Long articleId);

    int increaseCommentStats(@Param("articleId") Long articleId);

    int decreaseCommentStats(@Param("articleId") Long articleId, @Param("deletedCount") Integer deletedCount);

    int logicalDeleteById(@Param("articleId") Long articleId);
}
