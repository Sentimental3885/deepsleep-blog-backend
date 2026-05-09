package com.sentiexception.content.article.controller;

import com.sentiexception.common.result.Result;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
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
}
