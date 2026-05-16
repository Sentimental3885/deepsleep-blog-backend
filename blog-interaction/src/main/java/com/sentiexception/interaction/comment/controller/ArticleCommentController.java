package com.sentiexception.interaction.comment.controller;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.common.result.Result;
import com.sentiexception.framework.security.anno.PublicApi;
import com.sentiexception.interaction.comment.service.ArticleCommentService;
import com.sentiexception.interaction.comment.dto.CommentCursorQueryParam;
import com.sentiexception.interaction.comment.dto.PostCommentRequest;
import com.sentiexception.interaction.comment.vo.ArticleCommentListItemVO;
import com.sentiexception.interaction.comment.vo.CommentReplyListItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    @DeleteMapping("/api/comments/{commentId}")
    public Result<Void> deleteMyComment(@PathVariable Long commentId) {
        articleCommentService.deleteMyComment(commentId);
        return Result.ok();
    }

    @PublicApi(operationalAuth = true)
    @GetMapping("/articles/{articleId}/comments")
    public Result<CursorPageResult<ArticleCommentListItemVO>> getArticleComment(
            @PathVariable Long articleId,
            @Validated @ModelAttribute CommentCursorQueryParam queryParam
    ) {
        return Result.success(articleCommentService.getArticleComments(articleId, queryParam));
    }

    @PublicApi(operationalAuth = true)
    @GetMapping("/comments/{commentId}/replies")
    public Result<CursorPageResult<CommentReplyListItemVO>> getCommentReply(
            @PathVariable Long commentId,
            @Validated @ModelAttribute CommentCursorQueryParam queryParam
    ) {
        return Result.success(articleCommentService.getCommentReplies(commentId, queryParam));
    }
}
