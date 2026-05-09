package com.sentiexception.content.article.service;

import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.vo.ArticleDetailVO;

/**
 * 文章用户侧业务服务。
 * 负责处理文章创建、作者归属、分类校验、标签绑定和发布状态等核心流程。
 */
public interface ArticleService {

    /**
     * 创建并发布一篇 Markdown 文章。
     * 作者 ID 从当前登录用户上下文获取。
     *
     * @param request 创建文章请求体
     * @return 创建成功后的文章详情
     */
    ArticleDetailVO create(ArticleCreateRequest request);

    /**
     * 保存一篇 Markdown 草稿文章。
     * 作者 ID 从当前登录用户上下文获取，文章状态固定为草稿，发布时间保持为空。
     *
     * @param request 草稿文章请求体
     * @return 保存成功后的文章详情
     */
    ArticleDetailVO createDraft(ArticleDraftRequest request);
}
