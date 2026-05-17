package com.sentiexception.interaction.like.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sentiexception.interaction.like.domain.entity.ArticleLike;
import com.sentiexception.interaction.like.dto.LikedArticleListItemRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ArticleLikeMapper extends BaseMapper<ArticleLike> {

    List<LikedArticleListItemRow> selectLikedArticleCursorPage(
            @Param("userId") Long userId,
            @Param("lastSortValue") Long lastSortValue,
            @Param("lastId") Long lastId,
            @Param("limit") Integer limit
    );
}
