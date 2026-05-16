package com.sentiexception.interaction.comment.controller;

import com.sentiexception.common.result.Result;
import com.sentiexception.interaction.comment.service.ArticleCommentService;
import com.sentiexception.interaction.dto.PostCommentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ArticleCommentController {

    private final ArticleCommentService articleCommentService;

    @PostMapping("/articles/{articleId}/comments")
    public Result<Void> postArticleComment(
            @PathVariable Long articleId,
            @Validated @RequestBody PostCommentRequest request
    ) {
        articleCommentService.postArticleComment(articleId, request);
        return Result.ok();
    }

    @PostMapping("/comments/{commentId}")
    public Result<Void> replyComment(
            @PathVariable Long commentId,
            @Validated @RequestBody PostCommentRequest request
    ) {
        articleCommentService.replyComment(commentId, request);
        return Result.ok();
    }
}
