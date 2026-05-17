package com.sentiexception.interaction.like.controller;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.common.result.Result;
import com.sentiexception.interaction.like.dto.LikedArticleQueryParam;
import com.sentiexception.interaction.like.service.ArticleLikeService;
import com.sentiexception.interaction.like.vo.LikedArticleListItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ArticleLikeController {

    private final ArticleLikeService articleLikeService;

    @PostMapping("/articles/{articleId}/like")
    public Result<Void> likeArticle(@PathVariable Long articleId) {
        articleLikeService.likeArticle(articleId);
        return Result.ok();
    }

    @DeleteMapping("/articles/{articleId}/like")
    public Result<Void> unlikeArticle(@PathVariable Long articleId) {
        articleLikeService.unlikeArticle(articleId);
        return Result.ok();
    }

    @GetMapping("/users/me/liked-articles")
    public Result<CursorPageResult<LikedArticleListItemVO>> getLikedArticles(
            @Validated @ModelAttribute LikedArticleQueryParam queryParam
    ) {
        return Result.success(articleLikeService.getLikedArticles(queryParam));
    }
}
