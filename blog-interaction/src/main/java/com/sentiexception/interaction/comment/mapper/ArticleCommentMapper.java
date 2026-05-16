package com.sentiexception.interaction.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.interaction.comment.domain.entity.ArticleComment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleCommentMapper extends BaseMapper<ArticleComment> {

    void logicalDeleteById(Long commentId);

    void logicalDeleteCommentTree(Long commentId);

    void logicalDeleteByArticleId(Long articleId);
}
