package com.sentiexception.content.tag.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.domain.entity.ArticleTag;
import com.sentiexception.content.tag.domain.entity.Tag;
import com.sentiexception.content.tag.domain.enums.TagStatus;
import com.sentiexception.content.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TagApiImpl implements TagApi {

    private final TagMapper tagMapper;

    @Override
    public  Map<String, String> normalizeTagNames(List<String> tagNames) {
        Map<String, String> result = new LinkedHashMap<>();
        if (tagNames == null || tagNames.isEmpty()) {
            return result;
        }

        for (String tagName : tagNames) {
            String displayName = normalizeDisplayName(tagName);
            if (!StringUtils.hasText(displayName)) {
                continue;
            }
            String normalizedName = normalizeName(displayName);
            if (StringUtils.hasText(normalizedName)) {
                result.putIfAbsent(normalizedName, displayName);
            }
        }
        return result;
    }

    private String normalizeDisplayName(String tagName) {
        if (tagName == null) {
            return "";
        }
        return tagName.trim().replaceAll("\\s+", " ");
    }

    private  String normalizeName(String tagName) {
        String normalized = Normalizer.normalize(tagName, Normalizer.Form.NFKC);
        return normalized.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    @Override
    public List<Tag> loadOrCreateTags(List<String> tagNames, Long authorId) {
        Map<String, String> normalizedToName = normalizeTagNames(tagNames);
        if (normalizedToName.isEmpty()) {
            return List.of();
        }

        return normalizedToName.entrySet()
                .stream()
                .map(entry -> loadOrCreateTag(entry.getValue(), entry.getKey(), authorId))
                .toList();
    }

    private Tag loadOrCreateTag(String name, String normalizedName, Long authorId) {
        Tag tag = tagMapper.selectOne(
                new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getNormalizedName, normalizedName)
                        .last("limit 1")
        );
        if (tag != null) {
            if (tag.getStatus() == TagStatus.DISABLED) {
                throw new BizException(BizCode.TAG_INVALID);
            }
            return tag;
        }

        Tag newTag = Tag.builder()
                .name(name)
                .normalizedName(normalizedName)
                .createdBy(authorId)
                .build();
        tagMapper.insert(newTag);
        return newTag;
    }

    @Override
    public void insertArticleTags(Long articleId, List<Tag> tags) {
        for (Tag tag : tags) {
            ArticleTag articleTag = ArticleTag.builder()
                    .articleId(articleId)
                    .tagId(tag.getId())
                    .build();
            tagMapper.insertArticleTag(articleTag);
        }
    }
}
