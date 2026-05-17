package com.sentiexception.admin.vo;

public record OverviewVO(
        Long userCount,
        Long articleCount,
        Long todayNewUsers,
        Long todayNewArticles,
        Long blockedArticleCount
) {
}
