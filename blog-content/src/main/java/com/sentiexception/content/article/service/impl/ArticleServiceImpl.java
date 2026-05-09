package com.sentiexception.content.article.service.impl;

import com.sentiexception.auth.context.CurrentUser;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.dto.ArticleCreateRequest;
import com.sentiexception.content.article.dto.ArticleDraftRequest;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.ArticleService;
import com.sentiexception.content.article.vo.ArticleDetailVO;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.domain.entity.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final CategoryApi categoryApi;
    private final TagApi tagApi;

    @Override
    @Transactional
    public ArticleDetailVO create(ArticleCreateRequest request) {
        Long authorId = CurrentUser.id();
        Category category = categoryApi.loadEnabledCategory(request.categoryId());
        List<Tag> tags = tagApi.loadOrCreateTags(request.tagNames(), authorId);

        Article article = Article.builder()
                .authorId(authorId)
                .title(request.title())
                .summary(request.summary())
                .coverKey(request.coverKey())
                .content(request.content())
                .categoryId(category.getId())
                .status(ArticleStatus.PUBLISHED)
                .visibility(request.visibility())
                .publishedAt(LocalDateTime.now())
                .build();
        articleMapper.insert(article);

        tagApi.insertArticleTags(article.getId(), tags);
        return ArticleDetailVO.of(articleMapper.selectById(article.getId()), category, tags);
    }

    @Override
    @Transactional
    public ArticleDetailVO createDraft(ArticleDraftRequest request) {
        Long authorId = CurrentUser.id();
        Category category = categoryApi.loadEnabledCategory(request.categoryId());
        List<Tag> tags = tagApi.loadOrCreateTags(request.tagNames(), authorId);

        Article article = Article.builder()
                .authorId(authorId)
                .title(request.title())
                .summary(request.summary())
                .coverKey(request.coverKey())
                .content(request.content())
                .categoryId(category.getId())
                .status(ArticleStatus.DRAFT)
                .build();
        articleMapper.insert(article);

        tagApi.insertArticleTags(article.getId(), tags);
        return ArticleDetailVO.of(articleMapper.selectById(article.getId()), category, tags);
    }
}
