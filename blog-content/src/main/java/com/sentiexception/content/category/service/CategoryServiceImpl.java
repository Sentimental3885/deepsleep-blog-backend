package com.sentiexception.content.category.service;

import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.category.vo.CategoryDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryApi categoryApi;

    @Override
    public List<CategoryDetailVO> listCategories() {
        return categoryApi.listCategories()
                .stream()
                .map(CategoryDetailVO::of)
                .toList();
    }

}
