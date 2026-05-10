package com.sentiexception.content.article.controller;

import com.sentiexception.auth.anno.PublicApi;
import com.sentiexception.common.result.Result;
import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.dto.MyArticleQueryParam;
import com.sentiexception.content.article.dto.ArticleUpdateRequest;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.article.vo.MyArticleListItemVO;
import com.sentiexception.content.article.vo.PublicArticleListItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PublicApi
    @GetMapping
    public Result<CursorPageResult<PublicArticleListItemVO>> publicArticles(@Validated MyArticleQueryParam queryParam) {
        return Result.success(articleService.publicArticles(queryParam));
    }

    @PublicApi
    @GetMapping("/{articleId}")
    public Result<ArticleDetailVO> articleDetail(@PathVariable Integer articleId) {
        return Result.success(articleService.articleDetail(articleId));
    }
}
