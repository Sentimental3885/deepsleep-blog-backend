package com.sentiexception.content.category.api;

import com.sentiexception.content.category.domain.entity.Category;

/**
 * 分类领域对内协作接口。
 */
public interface CategoryApi {

    /**
     * 加载启用状态的分类。
     *
     * @param categoryId 分类 ID
     * @return 已存在且启用的分类实体
     * @throws com.sentiexception.common.exception.BizException 分类不存在或未启用时抛出业务异常
     */
    Category loadEnabledCategory(Long categoryId);
}
