package com.sentiexception.content.category.controller;

import com.sentiexception.common.result.Result;
import com.sentiexception.content.category.service.CategoryService;
import com.sentiexception.content.category.vo.CategoryDetailVO;
import com.sentiexception.framework.security.anno.PublicApi;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PublicApi
    @GetMapping
    public Result<List<CategoryDetailVO>> listCategories() {
        return Result.success(categoryService.listCategories());
    }
}
