package com.sentiexception.content.category.api.impl;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.category.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryApiImpl implements CategoryApi {

    private final CategoryMapper categoryMapper;

    @Override
    public Category loadEnabledCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(BizCode.CATEGORY_NOT_FOUND);
        }
        if (!Boolean.TRUE.equals(category.getEnabled())) {
            throw new BizException(BizCode.CATEGORY_INVALID);
        }
        return category;
    }
}
