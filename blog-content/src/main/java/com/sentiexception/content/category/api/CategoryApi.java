package com.sentiexception.content.category.api;

import com.sentiexception.content.category.domain.entity.Category;

import java.util.List;

/**
 * 分类领域对内协作接口。
 */
public interface CategoryApi {

    /**
     * 创建分类。
     *
     * @param category 待创建的分类实体
     * @return 创建成功后的分类实体
     */
    Category createCategory(Category category);

    /**
     * 根据 ID 加载分类。
     *
     * @param categoryId 分类 ID
     * @return 已存在的分类实体
     * @throws com.sentiexception.common.exception.BizException 分类不存在时抛出业务异常
     */
    Category loadCategory(Long categoryId);

    /**
     * 查询全部分类。
     *
     * @return 按 ID 升序排列的分类列表
     */
    List<Category> listCategories();

    /**
     * 查询启用状态的分类。
     *
     * @return 按 ID 升序排列的启用分类列表
     */
    List<Category> listEnabledCategories();

    /**
     * 更新分类。
     *
     * @param category 待更新的分类实体，必须包含分类 ID
     * @return 更新后的分类实体
     * @throws com.sentiexception.common.exception.BizException 分类不存在时抛出业务异常
     */
    Category updateCategory(Category category);

    /**
     * 删除分类。
     *
     * @param categoryId 分类 ID
     * @throws com.sentiexception.common.exception.BizException 分类不存在时抛出业务异常
     */
    void deleteCategory(Long categoryId);

    /**
     * 加载启用状态的分类。
     *
     * @param categoryId 分类 ID
     * @return 已存在且启用的分类实体
     * @throws com.sentiexception.common.exception.BizException 分类不存在或未启用时抛出业务异常
     */
    Category loadEnabledCategory(Long categoryId);
}
