package com.sentiexception.content.category.service;

import com.sentiexception.content.category.vo.CategoryDetailVO;

import java.util.List;

/**
 * 分类用户侧业务服务。
 */
public interface CategoryService {

    /**
     * 查询可展示的分类列表。
     *
     * @return 启用状态的分类详情列表
     */
    List<CategoryDetailVO> listCategories();
}
