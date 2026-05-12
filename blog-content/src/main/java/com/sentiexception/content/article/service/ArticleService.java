package com.sentiexception.content.article.service;

import com.sentiexception.common.page.CursorPageResult;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.dto.ArticleUpdateRequest;
import com.sentiexception.content.article.dto.MyArticleQueryParam;
import com.sentiexception.content.article.dto.PublicArticleQueryParam;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.article.vo.MyArticleListItemVO;
import com.sentiexception.content.article.vo.PublicArticleListItemVO;

/**
 * 文章用户侧业务服务。
 * <p>
 * 负责处理文章创建、草稿、编辑、删除、发布状态流转以及列表和详情查询。
 */
public interface ArticleService {

    /**
     * 创建并发布一篇 Markdown 文章。
     * <p>
     * 作者 ID 从当前登录用户上下文获取，创建成功后会绑定文章标签。
     *
     * @param request 创建文章请求体
     * @return 创建成功后的文章详情
     */
    ArticleDetailVO create(ArticleCreateRequest request);

    /**
     * 保存一篇 Markdown 草稿文章。
     * <p>
     * 作者 ID 从当前登录用户上下文获取，文章状态固定为草稿，发布时间保持为空。
     *
     * @param request 草稿文章请求体
     * @return 保存成功后的文章详情
     */
    ArticleDetailVO createDraft(ArticleDraftRequest request);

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

    /**
     * 游标分页查询当前登录用户自己的文章列表。
     * <p>
     * 查询范围限定为当前用户未删除文章，支持按状态、关键词、分类过滤，
     * 并按创建时间或热度进行稳定排序。
     *
     * @param queryParam 我的文章列表查询参数
     * @return 当前用户文章游标分页结果
     */
    CursorPageResult<MyArticleListItemVO> myArticles(MyArticleQueryParam queryParam);

    /**
     * 游标分页查询公开文章列表。
     * <p>
     * 面向未登录或已登录用户的公开浏览场景，支持关键词、分类、标签、作者和排序条件过滤。
     *
     * @param queryParam 公开文章列表查询参数
     * @return 公开文章游标分页结果
     */
    CursorPageResult<PublicArticleListItemVO> publicArticles(PublicArticleQueryParam queryParam);

    /**
     * 查询文章详情。
     * <p>
     * 游客只能查看已发布、公开且未删除的文章；作者本人可以查看自己的未删除文章；
     * 管理员可查看所有未删除文章。查询成功时会触发文章浏览量递增。
     *
     * @param articleId 文章 ID
     * @return 文章详情
     */
    ArticleDetailVO articleDetail(Long articleId);
}
