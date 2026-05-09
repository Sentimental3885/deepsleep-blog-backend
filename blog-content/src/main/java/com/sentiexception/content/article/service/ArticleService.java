package com.sentiexception.content.article.service;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.dto.MyArticleQueryParam;
import com.sentiexception.content.article.dto.ArticleUpdateRequest;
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

    /**
     * 游标分页查询当前登录用户自己的未删除文章。
     * <p>
     * 默认查询全部状态，支持按状态、关键词、分类和排序方式过滤，返回结果用于前端下拉加载。
     *
     * @param queryParam 我的文章查询参数
     * @return 游标分页文章详情列表
     */
    CursorPageResult<ArticleDetailVO> mine(MyArticleQueryParam queryParam);

    /**
     * 编辑当前登录用户自己的文章。
     * <p>
     * 仅允许作者本人编辑未删除文章；普通用户不能编辑已被管理员屏蔽的文章。
     * 编辑时会重新校验分类、替换文章标签关联，并同步维护标签文章数。
     *
     * @param articleId 文章 ID
     * @param request   文章编辑请求体
     * @return 编辑成功后的文章详情
     */
    ArticleDetailVO update(Long articleId, ArticleUpdateRequest request);

    /**
     * 逻辑删除当前登录用户自己的文章。
     * <p>
     * 删除时会设置删除标记与删除时间，移除文章标签关联，并同步减少标签文章数。
     *
     * @param articleId 文章 ID
     */
    void delete(Long articleId);

    /**
     * 发布当前登录用户自己的草稿文章。
     * <p>
     * 仅允许从草稿状态发布为公开文章；如果文章从未发布过，则写入当前发布时间；
     * 如果已有发布时间，则保留原发布时间。
     *
     * @param articleId 文章 ID
     */
    void publish(Long articleId);

    /**
     * 将当前登录用户自己的已发布文章转回草稿。
     * <p>
     * 仅允许从已发布状态转为草稿，原发布时间保持不变。
     *
     * @param articleId 文章 ID
     */
    void unpublish(Long articleId);
}
