package com.sentiexception.content.article.controller;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.common.result.Result;
import com.sentiexception.content.article.dto.*;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.article.vo.MyArticleListItemVO;
import com.sentiexception.content.article.vo.PublicArticleListItemVO;
import com.sentiexception.framework.security.anno.PublicApi;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    public Result<ArticleDetailVO> create(@Validated @RequestBody ArticleCreateRequest request) {
        return Result.success(articleService.create(request));
    }

    @PostMapping("/drafts")
    public Result<ArticleDetailVO> createDraft(@Validated @RequestBody ArticleDraftRequest request) {
        return Result.success(articleService.createDraft(request));
    }

    @PutMapping("/{articleId}")
    public Result<ArticleDetailVO> update(
            @PathVariable Long articleId,
            @Validated @RequestBody ArticleUpdateRequest request
    ) {
        return Result.success(articleService.update(articleId, request));
    }

    @DeleteMapping("/{articleId}")
    public Result<Void> delete(@PathVariable Long articleId) {
        articleService.delete(articleId);
        return Result.ok();
    }

    @PostMapping("/{articleId}/publish")
    public Result<Void> publish(@PathVariable Long articleId) {
        articleService.publish(articleId);
        return Result.ok();
    }

    @PostMapping("/{articleId}/unpublish")
    public Result<Void> unpublish(@PathVariable Long articleId) {
        articleService.unpublish(articleId);
        return Result.ok();
    }

    @GetMapping("/mine")
    public Result<CursorPageResult<MyArticleListItemVO>> myArticles(@Validated MyArticleQueryParam queryParam) {
        return Result.success(articleService.myArticles(queryParam));
    }

    @PublicApi(operationalAuth = true)
    @GetMapping
    public Result<CursorPageResult<PublicArticleListItemVO>> publicArticles(@Validated PublicArticleQueryParam queryParam) {
        return Result.success(articleService.publicArticles(queryParam));
    }

    @PublicApi(operationalAuth = true)
    @GetMapping("/{articleId}")
    public Result<ArticleDetailVO> articleDetail(@PathVariable Long articleId) {
        return Result.success(articleService.articleDetail(articleId));
    }
}
