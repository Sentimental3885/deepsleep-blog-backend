package com.sentiexception.interaction.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.interaction.comment.domain.entity.ArticleComment;
import com.sentiexception.interaction.comment.dto.ArticleCommentListItemRow;
import com.sentiexception.interaction.comment.dto.CommentReplyListItemRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleCommentMapper extends BaseMapper<ArticleComment> {

    List<ArticleCommentListItemRow> selectArticleCommentCursorPage(
            @Param("articleId") Long articleId,
            @Param("lastSortValue") Long lastSortValue,
            @Param("lastId") Long lastId,
            @Param("limit") Integer limit
    );

    List<CommentReplyListItemRow> selectCommentReplyCursorPage(
            @Param("commentId") Long commentId,
            @Param("lastSortValue") Long lastSortValue,
            @Param("lastId") Long lastId,
            @Param("limit") Integer limit
    );

    int countNormalCommentTree(@Param("articleId") Long articleId, @Param("commentId") Long commentId);

    int logicalDeleteById(@Param("commentId") Long commentId);

    int logicalDeleteCommentTree(@Param("articleId") Long articleId, @Param("commentId") Long commentId);

    int logicalDeleteByArticleId(@Param("articleId") Long articleId);
}
