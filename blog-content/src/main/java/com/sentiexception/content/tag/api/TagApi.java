package com.sentiexception.content.tag.api;

import com.sentiexception.content.tag.api.model.TagInfo;
import com.sentiexception.content.tag.domain.entity.Tag;

import java.util.List;
import java.util.Map;

/**
 * 标签领域对内协作接口。
 */
public interface TagApi {

    /**
     * 规范化前端传入的标签名列表。
     * <p>
     * 返回值使用 {@code normalizedName -> displayName} 的结构：
     * {@code normalizedName} 用于查找唯一标签，{@code displayName} 用于创建标签时保留展示名称。
     *
     * @param tagNames 原始标签名列表
     * @return 去空、去重并规范化后的标签名映射
     */
    Map<String, String> normalizeTagNames(List<String> tagNames);

    /**
     * 根据标签名加载已有标签；如果标签不存在，则创建新标签。
     *
     * @param tagNames 原始标签名列表
     * @param authorId 当前文章作者 ID，用作新标签的创建人
     * @return 与规范化后标签名对应的标签实体列表
     */
    List<Tag> loadOrCreateTags(List<String> tagNames, Long authorId);

    /**
     * 批量写入文章与标签的关联关系。
     *
     * @param articleId 文章 ID
     * @param tags      需要绑定到文章上的标签列表
     */
    void insertArticleTags(Long articleId, List<Tag> tags);

    /**
     * 替换文章的全部标签关联，并同步维护标签文章数。
     *
     * @param articleId 文章 ID
     * @param tags      新的标签列表
     */
    void replaceArticleTags(Long articleId, List<Tag> tags);

    /**
     * 删除文章的全部标签关联，并同步减少标签文章数。
     *
     * @param articleId 文章 ID
     */
    void deleteArticleTags(Long articleId);

    /**
     * 根据文章Id批量查询对应标签。
     *
     * @param articleIds 文章ID
     */
    Map<Long, List<TagInfo>> selectArticleTagsBatch(List<Long> articleIds);
}
