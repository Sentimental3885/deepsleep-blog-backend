package com.sentiexception.interaction.like.service;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.interaction.like.dto.LikedArticleQueryParam;
import com.sentiexception.interaction.like.vo.LikedArticleListItemVO;

public interface ArticleLikeService {

    void likeArticle(Long articleId);

    void unlikeArticle(Long articleId);

    CursorPageResult<LikedArticleListItemVO> getLikedArticles(LikedArticleQueryParam queryParam);
}
