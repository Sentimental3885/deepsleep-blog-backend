package com.sentiexception.interaction.like.controller;

import com.sentiexception.common.result.Result;
import com.sentiexception.interaction.like.service.ArticleLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ArticleLikeController {

    private final ArticleLikeService articleLikeService;

    @PostMapping("/api/articles/{articleId}/like")
    public Result<Void> likeArticle(@PathVariable Long articleId) {
        articleLikeService.likeArticle(articleId);
        return Result.ok();
    }

    @DeleteMapping("/api/articles/{articleId}/like")
    public Result<Void> unlikeArticle(@PathVariable Long articleId) {
        articleLikeService.unlikeArticle(articleId);
        return Result.ok();
    }
}
