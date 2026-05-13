package com.sentiexception.content.category.api.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.category.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryApiImpl implements CategoryApi {

    private final CategoryMapper categoryMapper;

    @Override
    public Category createCategory(Category category) {
        categoryMapper.insert(category);
        return loadCategory(category.getId());
    }

    @Override
    public Category loadCategory(Long categoryId) {
        if (categoryId == null) {
            throw new BizException(BizCode.CATEGORY_NOT_FOUND);
        }

        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(BizCode.CATEGORY_NOT_FOUND);
        }
        return category;
    }

    @Override
    public List<Category> listCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getId)
        );
    }

    @Override
    public List<Category> listEnabledCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getEnabled, true)
                        .orderByAsc(Category::getId)
        );
    }

    @Override
    public Category updateCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new BizException(BizCode.CATEGORY_NOT_FOUND);
        }

        int updated = categoryMapper.updateById(category);
        if (updated == 0) {
            throw new BizException(BizCode.CATEGORY_NOT_FOUND);
        }
        return loadCategory(category.getId());
    }

    @Override
    public void deleteCategory(Long categoryId) {
        loadCategory(categoryId);
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public Category loadEnabledCategory(Long categoryId) {
        Category category = loadCategory(categoryId);
        if (!Boolean.TRUE.equals(category.getEnabled())) {
            throw new BizException(BizCode.CATEGORY_INVALID);
        }
        return category;
    }
}
