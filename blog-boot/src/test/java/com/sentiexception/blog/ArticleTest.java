package com.sentiexception.blog;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.sentiexception.auth.config.AuthWebConfig;
import com.sentiexception.auth.interceptor.JwtAuthenticationInterceptor;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.common.page.Cursor;
import com.sentiexception.common.page.CursorUtils;
import com.sentiexception.content.article.controller.ArticleController;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.dto.ArticleDetailRow;
import com.sentiexception.content.article.dto.ArticleSortType;
import com.sentiexception.content.article.dto.MyArticleListItemRow;
import com.sentiexception.content.article.dto.PublicArticleListItemRow;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.impl.ArticleServiceImpl;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.api.model.TagInfo;
import com.sentiexception.content.tag.domain.entity.Tag;
import com.sentiexception.framework.exception.GlobalExceptionHandler;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcClientAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ArticleTest.TestApplication.class)
@AutoConfigureMockMvc
class ArticleTest {

    private static final Long USER_ID = 7L;
    private static final Integer TOKEN_VERSION = 3;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenUtils jwtTokenUtils;

    @Autowired
    private TokenRedisOperator tokenRedisOperator;

    @Autowired
    private UserAuthApi userAuthApi;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryApi categoryApi;

    @Autowired
    private TagApi tagApi;

    @Autowired
    private FileStorage fileStorage;

    @BeforeEach
    void setUp() {
        reset(jwtTokenUtils, tokenRedisOperator, userAuthApi, articleMapper, categoryApi, tagApi, fileStorage);

        when(jwtTokenUtils.parse("valid-access-token"))
                .thenReturn(new JwtPayload(USER_ID, UserRole.USER.getCode(), TOKEN_VERSION));
        when(userAuthApi.loadAuthInfoById(USER_ID))
                .thenReturn(Optional.of(normalUser()));
        when(tokenRedisOperator.getTokenVersion(USER_ID))
                .thenReturn(Optional.of(TOKEN_VERSION));
    }

    @Test
    void createArticleShouldPublishMarkdownAndBindTags() throws Exception {
        Category category = Category.builder()
                .id(10L)
                .name("Tech")
                .enabled(true)
                .build();
        List<Tag> tags = List.of(
                Tag.builder().id(100L).name("Java").normalizedName("java").build(),
                Tag.builder().id(101L).name("Spring Boot").normalizedName("spring boot").build()
        );
        AtomicReference<Article> insertedArticle = new AtomicReference<>();

        when(categoryApi.loadEnabledCategory(10L)).thenReturn(category);
        when(tagApi.loadOrCreateTags(anyList(), eq(USER_ID))).thenReturn(tags);
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(99L);
            insertedArticle.set(article);
            return 1;
        }).when(articleMapper).insert(any(Article.class));
        when(articleMapper.selectById(99L)).thenAnswer(_ -> insertedArticle.get());

        mockMvc.perform(
                        post("/articles")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of(
                                        "title", "Markdown Article",
                                        "content", "## hello\ncontent",
                                        "summary", "short summary",
                                        "coverKey", "/cover/default",
                                        "categoryId", 10L,
                                        "tagNames", List.of(" Java ", "Spring   Boot"),
                                        "visibility", ArticleVisibility.PUBLIC.getCode()
                                )))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.authorId").value(USER_ID))
                .andExpect(jsonPath("$.data.title").value("Markdown Article"))
                .andExpect(jsonPath("$.data.content").value("## hello\ncontent"))
                .andExpect(jsonPath("$.data.categoryName").value("Tech"))
                .andExpect(jsonPath("$.data.status").value(ArticleStatus.PUBLISHED.getCode()))
                .andExpect(jsonPath("$.data.tags[0].name").value("Java"))
                .andExpect(jsonPath("$.data.tags[1].name").value("Spring Boot"));

        Article article = insertedArticle.get();
        assertEquals(USER_ID, article.getAuthorId());
        assertEquals(ArticleStatus.PUBLISHED, article.getStatus());
        assertEquals("## hello\ncontent", article.getContent());
        assertNotNull(article.getPublishedAt());
        verify(tagApi).insertArticleTags(99L, tags);
    }

    @Test
    void createDraftShouldSaveDraftWithoutPublishedAt() throws Exception {
        Category category = Category.builder()
                .id(10L)
                .name("Tech")
                .enabled(true)
                .build();
        List<Tag> tags = List.of(
                Tag.builder().id(100L).name("Java").normalizedName("java").build()
        );
        AtomicReference<Article> insertedArticle = new AtomicReference<>();

        when(categoryApi.loadEnabledCategory(10L)).thenReturn(category);
        when(tagApi.loadOrCreateTags(anyList(), eq(USER_ID))).thenReturn(tags);
        doAnswer(invocation -> {
            Article article = invocation.getArgument(0);
            article.setId(1000L);
            insertedArticle.set(article);
            return 1;
        }).when(articleMapper).insert(any(Article.class));
        when(articleMapper.selectById(1000L)).thenAnswer(_ -> insertedArticle.get());

        mockMvc.perform(
                        post("/articles/drafts")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of(
                                        "title", "Draft Article",
                                        "content", "## draft\ncontent",
                                        "summary", "draft summary",
                                        "coverKey", "/cover/default",
                                        "categoryId", 10L,
                                        "tagNames", List.of("Java")
                                )))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(1000))
                .andExpect(jsonPath("$.data.authorId").value(USER_ID))
                .andExpect(jsonPath("$.data.title").value("Draft Article"))
                .andExpect(jsonPath("$.data.content").value("## draft\ncontent"))
                .andExpect(jsonPath("$.data.categoryName").value("Tech"))
                .andExpect(jsonPath("$.data.status").value(ArticleStatus.DRAFT.getCode()));

        Article article = insertedArticle.get();
        assertEquals(USER_ID, article.getAuthorId());
        assertEquals(ArticleStatus.DRAFT, article.getStatus());
        assertEquals("## draft\ncontent", article.getContent());
        assertNull(article.getPublishedAt());
        verify(tagApi).insertArticleTags(1000L, tags);
    }

    @Test
    void createArticleShouldRejectMissingAccessToken() throws Exception {
        mockMvc.perform(
                        post("/articles")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCreateBody())
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_ACCESS_TOKEN_MISSING.getCode()));
    }

    @Test
    void createArticleShouldRejectInvalidRequestBody() throws Exception {
        mockMvc.perform(
                        post("/articles")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of(
                                        "title", " ",
                                        "content", "markdown",
                                        "categoryId", 10L,
                                        "visibility", ArticleVisibility.PUBLIC.getCode()
                                )))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BizCode.BAD_REQUEST.getCode()));

        verifyNoInteractions(categoryApi, tagApi, articleMapper);
    }

    @Test
    void createArticleShouldReturnCategoryBizCodeWhenCategoryMissing() throws Exception {
        when(categoryApi.loadEnabledCategory(404L))
                .thenThrow(new BizException(BizCode.CATEGORY_NOT_FOUND));

        mockMvc.perform(
                        post("/articles")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of(
                                        "title", "Title",
                                        "content", "markdown",
                                        "categoryId", 404L,
                                        "visibility", ArticleVisibility.PUBLIC.getCode()
                                )))
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BizCode.CATEGORY_NOT_FOUND.getCode()));

        verifyNoInteractions(tagApi, articleMapper);
    }

    @Test
    void createArticleShouldReturnTagBizCodeWhenTagInvalid() throws Exception {
        Category category = Category.builder()
                .id(10L)
                .name("Tech")
                .enabled(true)
                .build();
        when(categoryApi.loadEnabledCategory(10L)).thenReturn(category);
        when(tagApi.loadOrCreateTags(anyList(), eq(USER_ID)))
                .thenThrow(new BizException(BizCode.TAG_INVALID));

        mockMvc.perform(
                        post("/articles")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCreateBody())
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BizCode.TAG_INVALID.getCode()));

        verifyNoInteractions(articleMapper);
    }

    @Test
    void mineArticlesShouldReturnCursorPageOfCurrentUserArticles() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        List<MyArticleListItemRow> rows = List.of(
                MyArticleListItemRow.builder()
                        .id(30L)
                        .title("hello one")
                        .summary("summary")
                        .coverKey("cover-30")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.PUBLISHED)
                        .visibility(ArticleVisibility.PUBLIC)
                        .viewCount(10L)
                        .likeCount(2L)
                        .commentCount(1L)
                        .hotScore(13L)
                        .createdAt(now)
                        .updatedAt(now)
                        .build(),
                MyArticleListItemRow.builder()
                        .id(29L)
                        .title("hello two")
                        .summary("summary")
                        .coverKey("cover-29")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.DRAFT)
                        .visibility(ArticleVisibility.PRIVATE)
                        .viewCount(9L)
                        .likeCount(2L)
                        .commentCount(1L)
                        .hotScore(12L)
                        .createdAt(now.minusMinutes(1))
                        .updatedAt(now.minusMinutes(1))
                        .build(),
                MyArticleListItemRow.builder()
                        .id(28L)
                        .title("hello three")
                        .summary("summary")
                        .coverKey("cover-28")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.BLOCKED)
                        .visibility(ArticleVisibility.PRIVATE)
                        .viewCount(8L)
                        .likeCount(2L)
                        .commentCount(1L)
                        .hotScore(11L)
                        .createdAt(now.minusMinutes(2))
                        .updatedAt(now.minusMinutes(2))
                        .build()
        );

        when(articleMapper.selectMyArticleCursorPage(
                eq(USER_ID),
                eq(ArticleStatus.PUBLISHED.getCode()),
                eq("hello"),
                eq(10L),
                eq(ArticleSortType.LATEST.getCode()),
                isNull(),
                isNull(),
                eq(3)
        )).thenReturn(rows);
        when(tagApi.selectArticleTagsBatch(List.of(30L, 29L)))
                .thenReturn(Map.of(30L, List.of(new TagInfo(100L, "Java"))));
        when(fileStorage.getUrl(any())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        String expectedNextCursor = CursorUtils.encodeCursor(new Cursor(now.minusMinutes(1), 29L));

        mockMvc.perform(
                        get("/articles/mine")
                                .header("token", "valid-access-token")
                                .param("size", "2")
                                .param("status", "1")
                                .param("keyword", " hello ")
                                .param("categoryId", "10")
                                .param("sort", ArticleSortType.LATEST.getCode().toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(30))
                .andExpect(jsonPath("$.data.items[0].coverUrl").value("https://cdn/cover-30"))
                .andExpect(jsonPath("$.data.items[0].tags[0].name").value("Java"))
                .andExpect(jsonPath("$.data.items[1].tags.length()").value(0))
                .andExpect(jsonPath("$.data.items[1].id").value(29))
                .andExpect(jsonPath("$.data.hasMore").value(true))
                .andExpect(jsonPath("$.data.nextCursor").value(expectedNextCursor));
    }

    @Test
    void mineArticlesShouldReturnEmptyCursorPageWhenNoRows() throws Exception {
        when(articleMapper.selectMyArticleCursorPage(
                eq(USER_ID),
                eq(ArticleStatus.DRAFT.getCode()),
                isNull(),
                isNull(),
                eq(ArticleSortType.LATEST.getCode()),
                isNull(),
                isNull(),
                eq(11)
        )).thenReturn(List.of());

        mockMvc.perform(
                        get("/articles/mine")
                                .header("token", "valid-access-token")
                                .param("sort", ArticleSortType.LATEST.getCode().toString())
                                .param("status", ArticleStatus.DRAFT.getCode().toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(0))
                .andExpect(jsonPath("$.data.hasMore").value(false))
                .andExpect(jsonPath("$.data.nextCursor").doesNotExist());

        verifyNoInteractions(tagApi, fileStorage);
    }

    @Test
    void mineArticlesShouldPassDecodedCreatedAtCursorToMapper() throws Exception {
        LocalDateTime cursorTime = LocalDateTime.of(2026, 5, 9, 13, 30, 0);
        Cursor cursor = new Cursor(cursorTime, 29L);

        when(articleMapper.selectMyArticleCursorPage(
                eq(USER_ID),
                isNull(),
                isNull(),
                isNull(),
                eq(ArticleSortType.LATEST.getCode()),
                eq(cursor.lastSortValue()),
                eq(29L),
                eq(11)
        )).thenReturn(List.of());

        mockMvc.perform(
                        get("/articles/mine")
                                .header("token", "valid-access-token")
                                .param("cursor", CursorUtils.encodeCursor(cursor))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(0))
                .andExpect(jsonPath("$.data.hasMore").value(false));
    }

    @Test
    void mineArticlesShouldBuildHotScoreCursorWhenSortByHottest() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        List<MyArticleListItemRow> rows = List.of(
                MyArticleListItemRow.builder()
                        .id(30L)
                        .title("hot one")
                        .summary("summary")
                        .coverKey("cover-30")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.PUBLISHED)
                        .visibility(ArticleVisibility.PUBLIC)
                        .viewCount(20L)
                        .likeCount(10L)
                        .commentCount(5L)
                        .hotScore(100L)
                        .createdAt(now)
                        .updatedAt(now)
                        .build(),
                MyArticleListItemRow.builder()
                        .id(29L)
                        .title("hot two")
                        .summary("summary")
                        .coverKey("cover-29")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.PUBLISHED)
                        .visibility(ArticleVisibility.PUBLIC)
                        .viewCount(15L)
                        .likeCount(8L)
                        .commentCount(3L)
                        .hotScore(90L)
                        .createdAt(now.minusMinutes(1))
                        .updatedAt(now.minusMinutes(1))
                        .build(),
                MyArticleListItemRow.builder()
                        .id(28L)
                        .title("hot three")
                        .summary("summary")
                        .coverKey("cover-28")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .status(ArticleStatus.PUBLISHED)
                        .visibility(ArticleVisibility.PUBLIC)
                        .viewCount(12L)
                        .likeCount(6L)
                        .commentCount(2L)
                        .hotScore(80L)
                        .createdAt(now.minusMinutes(2))
                        .updatedAt(now.minusMinutes(2))
                        .build()
        );

        when(articleMapper.selectMyArticleCursorPage(
                eq(USER_ID),
                isNull(),
                isNull(),
                isNull(),
                eq(ArticleSortType.HOTTEST.getCode()),
                isNull(),
                isNull(),
                eq(3)
        )).thenReturn(rows);
        when(tagApi.selectArticleTagsBatch(List.of(30L, 29L))).thenReturn(Map.of());
        when(fileStorage.getUrl(any())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        get("/articles/mine")
                                .header("token", "valid-access-token")
                                .param("size", "2")
                                .param("sort", ArticleSortType.HOTTEST.getCode().toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(30))
                .andExpect(jsonPath("$.data.items[1].id").value(29))
                .andExpect(jsonPath("$.data.hasMore").value(true))
                .andExpect(jsonPath("$.data.nextCursor").value(
                        CursorUtils.encodeCursor(new Cursor(90L, 29L))
                ));
    }

    @Test
    void publicArticlesShouldReturnLatestCursorPageWithFilters() throws Exception {
        LocalDateTime publishedAt = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        List<PublicArticleListItemRow> rows = List.of(
                PublicArticleListItemRow.builder()
                        .id(50L)
                        .title("public one")
                        .summary("summary")
                        .coverKey("cover-50")
                        .authorId(8L)
                        .authorName("Alice")
                        .authorAvatarKey("avatar/alice.png")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(100L)
                        .likeCount(20L)
                        .commentCount(5L)
                        .hotScore(125L)
                        .publishedAt(publishedAt)
                        .build(),
                PublicArticleListItemRow.builder()
                        .id(49L)
                        .title("public two")
                        .summary("summary")
                        .coverKey("cover-49")
                        .authorId(8L)
                        .authorName("Alice")
                        .authorAvatarKey("avatar/alice.png")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(90L)
                        .likeCount(18L)
                        .commentCount(4L)
                        .hotScore(112L)
                        .publishedAt(publishedAt.minusMinutes(1))
                        .build(),
                PublicArticleListItemRow.builder()
                        .id(48L)
                        .title("public three")
                        .summary("summary")
                        .coverKey("cover-48")
                        .authorId(8L)
                        .authorName("Alice")
                        .authorAvatarKey("avatar/alice.png")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(80L)
                        .likeCount(15L)
                        .commentCount(3L)
                        .hotScore(98L)
                        .publishedAt(publishedAt.minusMinutes(2))
                        .build()
        );

        when(articleMapper.selectPublicArticleCursorPage(
                eq("spring"),
                eq(10L),
                eq(100L),
                eq(8L),
                eq(ArticleSortType.LATEST.getCode()),
                isNull(),
                isNull(),
                eq(3),
                isNull()
        )).thenReturn(rows);
        when(tagApi.selectArticleTagsBatch(List.of(50L, 49L)))
                .thenReturn(Map.of(50L, List.of(new TagInfo(100L, "Spring"))));
        when(fileStorage.getUrl(any())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        get("/articles")
                                .param("size", "2")
                                .param("keyword", " spring ")
                                .param("categoryId", "10")
                                .param("tagId", "100")
                                .param("authorId", "8")
                                .param("sort", ArticleSortType.LATEST.getCode().toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(50))
                .andExpect(jsonPath("$.data.items[0].coverUrl").value("https://cdn/cover-50"))
                .andExpect(jsonPath("$.data.items[0].authorName").value("Alice"))
                .andExpect(jsonPath("$.data.items[0].authorAvatarUrl").value("https://cdn/avatar/alice.png"))
                .andExpect(jsonPath("$.data.items[0].tags[0].name").value("Spring"))
                .andExpect(jsonPath("$.data.items[0].liked").value(false))
                .andExpect(jsonPath("$.data.items[1].tags.length()").value(0))
                .andExpect(jsonPath("$.data.hasMore").value(true))
                .andExpect(jsonPath("$.data.nextCursor").value(
                        CursorUtils.encodeCursor(new Cursor(publishedAt.minusMinutes(1), 49L))
                ));
    }

    @Test
    void publicArticlesShouldReturnLikedStateForCurrentUser() throws Exception {
        LocalDateTime publishedAt = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        List<PublicArticleListItemRow> rows = List.of(
                PublicArticleListItemRow.builder()
                        .id(50L)
                        .title("liked public article")
                        .summary("summary")
                        .coverKey("cover-50")
                        .authorId(8L)
                        .authorName("Alice")
                        .authorAvatarKey("avatar/alice.png")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(100L)
                        .likeCount(20L)
                        .commentCount(5L)
                        .hotScore(125L)
                        .liked(true)
                        .publishedAt(publishedAt)
                        .build()
        );

        when(articleMapper.selectPublicArticleCursorPage(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq(ArticleSortType.LATEST.getCode()),
                isNull(),
                isNull(),
                eq(11),
                eq(USER_ID)
        )).thenReturn(rows);
        when(tagApi.selectArticleTagsBatch(List.of(50L))).thenReturn(Map.of());
        when(fileStorage.getUrl(any())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        get("/articles")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items[0].id").value(50))
                .andExpect(jsonPath("$.data.items[0].liked").value(true));
    }

    @Test
    void publicArticlesShouldPassDecodedPublishedAtCursorToMapper() throws Exception {
        LocalDateTime cursorTime = LocalDateTime.of(2026, 5, 9, 13, 30, 0);
        Cursor cursor = new Cursor(cursorTime, 49L);

        when(articleMapper.selectPublicArticleCursorPage(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq(ArticleSortType.LATEST.getCode()),
                eq(cursor.lastSortValue()),
                eq(49L),
                eq(11),
                isNull()
        )).thenReturn(List.of());

        mockMvc.perform(
                        get("/articles")
                                .param("cursor", CursorUtils.encodeCursor(cursor))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(0))
                .andExpect(jsonPath("$.data.hasMore").value(false));

        verifyNoInteractions(tagApi, fileStorage);
    }

    @Test
    void publicArticlesShouldBuildHotScoreCursorWhenSortByHottest() throws Exception {
        LocalDateTime publishedAt = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        List<PublicArticleListItemRow> rows = List.of(
                PublicArticleListItemRow.builder()
                        .id(50L)
                        .title("hot public one")
                        .summary("summary")
                        .coverKey("cover-50")
                        .authorId(8L)
                        .authorName("Alice")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(100L)
                        .likeCount(20L)
                        .commentCount(5L)
                        .hotScore(125L)
                        .publishedAt(publishedAt)
                        .build(),
                PublicArticleListItemRow.builder()
                        .id(49L)
                        .title("hot public two")
                        .summary("summary")
                        .coverKey("cover-49")
                        .authorId(8L)
                        .authorName("Alice")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(90L)
                        .likeCount(18L)
                        .commentCount(4L)
                        .hotScore(112L)
                        .publishedAt(publishedAt.minusMinutes(1))
                        .build(),
                PublicArticleListItemRow.builder()
                        .id(48L)
                        .title("hot public three")
                        .summary("summary")
                        .coverKey("cover-48")
                        .authorId(8L)
                        .authorName("Alice")
                        .categoryId(10L)
                        .categoryName("Tech")
                        .viewCount(80L)
                        .likeCount(15L)
                        .commentCount(3L)
                        .hotScore(98L)
                        .publishedAt(publishedAt.minusMinutes(2))
                        .build()
        );

        when(articleMapper.selectPublicArticleCursorPage(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq(ArticleSortType.HOTTEST.getCode()),
                isNull(),
                isNull(),
                eq(3),
                isNull()
        )).thenReturn(rows);
        when(tagApi.selectArticleTagsBatch(List.of(50L, 49L))).thenReturn(Map.of());
        when(fileStorage.getUrl(any())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        get("/articles")
                                .param("size", "2")
                                .param("sort", ArticleSortType.HOTTEST.getCode().toString())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].id").value(50))
                .andExpect(jsonPath("$.data.items[1].id").value(49))
                .andExpect(jsonPath("$.data.hasMore").value(true))
                .andExpect(jsonPath("$.data.nextCursor").value(
                        CursorUtils.encodeCursor(new Cursor(112L, 49L))
                ));
    }

    @Test
    void articleDetailShouldAllowVisitorToViewPublishedPublicArticleAndIncreaseViewCount() throws Exception {
        ArticleDetailRow row = articleDetailRow(99L, 8L, ArticleStatus.PUBLISHED, ArticleVisibility.PUBLIC, false);

        when(articleMapper.selectArticleDetailById(99L)).thenReturn(row);
        when(articleMapper.increaseViewCount(99L)).thenReturn(1);
        when(tagApi.selectArticleTagsBatch(List.of(99L)))
                .thenReturn(Map.of(99L, List.of(new TagInfo(100L, "Java"))));

        mockMvc.perform(get("/articles/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.title").value("Detail title"))
                .andExpect(jsonPath("$.data.content").value("detail markdown"))
                .andExpect(jsonPath("$.data.authorName").value("Alice"))
                .andExpect(jsonPath("$.data.categoryName").value("Tech"))
                .andExpect(jsonPath("$.data.status").value(ArticleStatus.PUBLISHED.getCode()))
                .andExpect(jsonPath("$.data.viewCount").value(11))
                .andExpect(jsonPath("$.data.tags[0].name").value("Java"));

        verify(articleMapper).increaseViewCount(99L);
    }

    @Test
    void articleDetailShouldAllowAuthorToViewOwnDraftWithAccessToken() throws Exception {
        ArticleDetailRow row = articleDetailRow(99L, USER_ID, ArticleStatus.DRAFT, ArticleVisibility.PRIVATE, false);

        when(articleMapper.selectArticleDetailById(99L)).thenReturn(row);
        when(articleMapper.increaseViewCount(99L)).thenReturn(1);
        when(tagApi.selectArticleTagsBatch(List.of(99L))).thenReturn(Map.of());

        mockMvc.perform(
                        get("/articles/99")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.status").value(ArticleStatus.DRAFT.getCode()))
                .andExpect(jsonPath("$.data.tags.length()").value(0));

        verify(articleMapper).increaseViewCount(99L);
    }

    @Test
    void articleDetailShouldRejectVisitorWhenArticleIsDraft() throws Exception {
        ArticleDetailRow row = articleDetailRow(99L, USER_ID, ArticleStatus.DRAFT, ArticleVisibility.PRIVATE, false);

        when(articleMapper.selectArticleDetailById(99L)).thenReturn(row);

        mockMvc.perform(get("/articles/99"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.ARTICLE_NOT_PUBLISHED.getCode()));

        verify(articleMapper, never()).increaseViewCount(99L);
        verifyNoInteractions(tagApi);
    }

    @Test
    void articleDetailShouldRejectDeletedArticle() throws Exception {
        ArticleDetailRow row = articleDetailRow(99L, USER_ID, ArticleStatus.PUBLISHED, ArticleVisibility.PUBLIC, true);

        when(articleMapper.selectArticleDetailById(99L)).thenReturn(row);

        mockMvc.perform(get("/articles/99"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value(BizCode.ARTICLE_DELETED.getCode()));

        verify(articleMapper, never()).increaseViewCount(99L);
        verifyNoInteractions(tagApi);
    }

    @Test
    void articleDetailShouldAllowAdminToViewBlockedArticleWithAccessToken() throws Exception {
        ArticleDetailRow row = articleDetailRow(99L, 8L, ArticleStatus.BLOCKED, ArticleVisibility.PRIVATE, false);

        when(jwtTokenUtils.parse("admin-access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.ADMIN.getCode(), TOKEN_VERSION));
        when(userAuthApi.loadAuthInfoById(1L))
                .thenReturn(Optional.of(adminUser()));
        when(tokenRedisOperator.getTokenVersion(1L))
                .thenReturn(Optional.of(TOKEN_VERSION));
        when(articleMapper.selectArticleDetailById(99L)).thenReturn(row);
        when(articleMapper.increaseViewCount(99L)).thenReturn(1);
        when(tagApi.selectArticleTagsBatch(List.of(99L))).thenReturn(Map.of());

        mockMvc.perform(
                        get("/articles/99")
                                .header("token", "admin-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.status").value(ArticleStatus.BLOCKED.getCode()));

        verify(articleMapper).increaseViewCount(99L);
    }

    @Test
    void updateArticleShouldEditOwnArticleAndReplaceTags() throws Exception {
        Category category = Category.builder()
                .id(20L)
                .name("Life")
                .enabled(true)
                .build();
        List<Tag> tags = List.of(
                Tag.builder().id(200L).name("Writing").normalizedName("writing").build(),
                Tag.builder().id(201L).name("Java").normalizedName("java").build()
        );
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .title("Old title")
                .content("old content")
                .summary("old summary")
                .coverKey("/old-cover")
                .categoryId(10L)
                .status(ArticleStatus.PUBLISHED)
                .visibility(ArticleVisibility.PUBLIC)
                .deleted(false)
                .build();
        AtomicReference<Article> updatedArticle = new AtomicReference<>();

        when(articleMapper.selectOne(any())).thenReturn(article);
        when(categoryApi.loadEnabledCategory(20L)).thenReturn(category);
        when(tagApi.loadOrCreateTags(anyList(), eq(USER_ID))).thenReturn(tags);
        doAnswer(invocation -> {
            Article update = invocation.getArgument(0);
            updatedArticle.set(update);
            article.setTitle(update.getTitle());
            article.setContent(update.getContent());
            article.setSummary(update.getSummary());
            article.setCoverKey(update.getCoverKey());
            article.setCategoryId(update.getCategoryId());
            return 1;
        }).when(articleMapper).updateById(any(Article.class));
        when(articleMapper.selectById(99L)).thenAnswer(_ -> article);

        mockMvc.perform(
                        put("/articles/99")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validUpdateBody())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(99))
                .andExpect(jsonPath("$.data.title").value("Updated title"))
                .andExpect(jsonPath("$.data.content").value("updated markdown"))
                .andExpect(jsonPath("$.data.categoryId").value(20))
                .andExpect(jsonPath("$.data.categoryName").value("Life"))
                .andExpect(jsonPath("$.data.tags[0].name").value("Writing"))
                .andExpect(jsonPath("$.data.tags[1].name").value("Java"));

        Article update = updatedArticle.get();
        assertEquals(99L, update.getId());
        assertEquals("Updated title", update.getTitle());
        assertEquals("updated markdown", update.getContent());
        assertEquals("updated summary", update.getSummary());
        assertEquals("/updated-cover", update.getCoverKey());
        assertEquals(20L, update.getCategoryId());
        assertNull(update.getUpdatedAt());
        verify(tagApi).replaceArticleTags(99L, tags);
    }

    @Test
    void updateBlockedArticleShouldRejectNormalUser() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.BLOCKED)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);

        mockMvc.perform(
                        put("/articles/99")
                                .header("token", "valid-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validUpdateBody())
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.ARTICLE_BLOCKED.getCode()));

        verifyNoInteractions(categoryApi, tagApi);
    }

    @Test
    void deleteArticleShouldLogicalDeleteOwnArticleAndRemoveTags() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .title("Title")
                .status(ArticleStatus.PUBLISHED)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);
        when(articleMapper.logicalDeleteById(99L)).thenReturn(1);

        mockMvc.perform(
                        delete("/articles/99")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        verify(articleMapper).logicalDeleteById(99L);
        verify(tagApi).deleteArticleTags(99L);
    }

    @Test
    void deleteArticleShouldRejectNonAuthor() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(999L)
                .status(ArticleStatus.PUBLISHED)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);

        mockMvc.perform(
                        delete("/articles/99")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.NOT_ARTICLE_AUTHOR.getCode()));

        verifyNoInteractions(categoryApi, tagApi);
    }

    @Test
    void publishDraftShouldPublishAsPublicArticleAndSetPublishedAtWhenMissing() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.DRAFT)
                .deleted(false)
                .build();
        AtomicReference<Article> publishedArticle = new AtomicReference<>();

        when(articleMapper.selectOne(any())).thenReturn(article);
        doAnswer(invocation -> {
            Article update = invocation.getArgument(0);
            publishedArticle.set(update);
            return 1;
        }).when(articleMapper).updateById(any(Article.class));

        mockMvc.perform(
                        post("/articles/99/publish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        Article update = publishedArticle.get();
        assertEquals(99L, update.getId());
        assertEquals(ArticleStatus.PUBLISHED, update.getStatus());
        assertEquals(ArticleVisibility.PUBLIC, update.getVisibility());
        assertNotNull(update.getPublishedAt());
        assertNull(update.getUpdatedAt());
    }

    @Test
    void publishDraftShouldKeepExistingPublishedAt() throws Exception {
        LocalDateTime originalPublishedAt = LocalDateTime.of(2026, 1, 2, 3, 4, 5);
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.DRAFT)
                .publishedAt(originalPublishedAt)
                .deleted(false)
                .build();
        AtomicReference<Article> publishedArticle = new AtomicReference<>();

        when(articleMapper.selectOne(any())).thenReturn(article);
        doAnswer(invocation -> {
            Article update = invocation.getArgument(0);
            publishedArticle.set(update);
            return 1;
        }).when(articleMapper).updateById(any(Article.class));

        mockMvc.perform(
                        post("/articles/99/publish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        assertEquals(originalPublishedAt, publishedArticle.get().getPublishedAt());
    }

    @Test
    void publishArticleShouldRejectAlreadyPublished() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.PUBLISHED)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);

        mockMvc.perform(
                        post("/articles/99/publish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BizCode.ARTICLE_ALREADY_PUBLISHED.getCode()));

        verifyNoInteractions(categoryApi, tagApi);
    }

    @Test
    void publishArticleShouldRejectNonAuthor() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(999L)
                .status(ArticleStatus.DRAFT)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);

        mockMvc.perform(
                        post("/articles/99/publish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.NOT_ARTICLE_AUTHOR.getCode()));

        verifyNoInteractions(categoryApi, tagApi);
    }

    @Test
    void unpublishArticleShouldTurnPublishedArticleBackToDraftAndKeepPublishedAt() throws Exception {
        LocalDateTime originalPublishedAt = LocalDateTime.of(2026, 1, 2, 3, 4, 5);
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.PUBLISHED)
                .publishedAt(originalPublishedAt)
                .deleted(false)
                .build();
        AtomicReference<Article> draftArticle = new AtomicReference<>();

        when(articleMapper.selectOne(any())).thenReturn(article);
        doAnswer(invocation -> {
            Article update = invocation.getArgument(0);
            draftArticle.set(update);
            return 1;
        }).when(articleMapper).updateById(any(Article.class));

        mockMvc.perform(
                        post("/articles/99/unpublish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        Article update = draftArticle.get();
        assertEquals(99L, update.getId());
        assertEquals(ArticleStatus.DRAFT, update.getStatus());
        assertNull(update.getPublishedAt());
        assertNull(update.getUpdatedAt());
    }

    @Test
    void unpublishArticleShouldRejectAlreadyDraft() throws Exception {
        Article article = Article.builder()
                .id(99L)
                .authorId(USER_ID)
                .status(ArticleStatus.DRAFT)
                .deleted(false)
                .build();

        when(articleMapper.selectOne(any())).thenReturn(article);

        mockMvc.perform(
                        post("/articles/99/unpublish")
                                .header("token", "valid-access-token")
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BizCode.ARTICLE_ALREADY_DRAFT.getCode()));

        verifyNoInteractions(categoryApi, tagApi);
    }

    private String validCreateBody() {
        return json(Map.of(
                "title", "Title",
                "content", "markdown",
                "summary", "summary",
                "coverKey", "/cover/default",
                "categoryId", 10L,
                "tagNames", List.of("Java"),
                "visibility", ArticleVisibility.PUBLIC.getCode()
        ));
    }

    private String validUpdateBody() {
        return json(Map.of(
                "title", "Updated title",
                "content", "updated markdown",
                "summary", "updated summary",
                "coverKey", "/updated-cover",
                "categoryId", 20L,
                "tagNames", List.of("Writing", "Java")
        ));
    }

    private ArticleDetailRow articleDetailRow(
            Long articleId,
            Long authorId,
            ArticleStatus status,
            ArticleVisibility visibility,
            Boolean deleted
    ) {
        LocalDateTime now = LocalDateTime.of(2026, 5, 9, 14, 0, 0);
        return ArticleDetailRow.builder()
                .id(articleId)
                .title("Detail title")
                .content("detail markdown")
                .summary("detail summary")
                .coverKey("cover-detail")
                .authorId(authorId)
                .authorName("Alice")
                .categoryId(10L)
                .categoryName("Tech")
                .status(status)
                .visibility(visibility)
                .deleted(deleted)
                .viewCount(10L)
                .likeCount(2L)
                .commentCount(1L)
                .createdAt(now)
                .updatedAt(now)
                .publishedAt(status == ArticleStatus.PUBLISHED ? now : null)
                .build();
    }

    private String json(Object body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private UserAuthInfo normalUser() {
        return new UserAuthInfo(
                USER_ID,
                "normal_user",
                "encoded-password",
                UserRole.USER,
                UserStatus.NORMAL,
                TOKEN_VERSION
        );
    }

    private UserAuthInfo adminUser() {
        return new UserAuthInfo(
                1L,
                "admin_user",
                "encoded-password",
                UserRole.ADMIN,
                UserStatus.NORMAL,
                TOKEN_VERSION
        );
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            JdbcTemplateAutoConfiguration.class,
            JdbcClientAutoConfiguration.class,
            MybatisPlusAutoConfiguration.class
    })
    @Import({
            ArticleController.class,
            ArticleServiceImpl.class,
            AuthWebConfig.class,
            JwtAuthenticationInterceptor.class,
            GlobalExceptionHandler.class,
            MockBeansConfig.class
    })
    static class TestApplication {
    }

    @TestConfiguration
    static class MockBeansConfig {

        @Bean
        JwtTokenUtils jwtTokenUtils() {
            return Mockito.mock(JwtTokenUtils.class);
        }

        @Bean
        TokenRedisOperator tokenRedisOperator() {
            return Mockito.mock(TokenRedisOperator.class);
        }

        @Bean
        UserAuthApi userAuthApi() {
            return Mockito.mock(UserAuthApi.class);
        }

        @Bean
        ArticleMapper articleMapper() {
            return Mockito.mock(ArticleMapper.class);
        }

        @Bean
        CategoryApi categoryApi() {
            return Mockito.mock(CategoryApi.class);
        }

        @Bean
        TagApi tagApi() {
            return Mockito.mock(TagApi.class);
        }

        @Bean
        FileStorage fileStorage() {
            return Mockito.mock(FileStorage.class);
        }
    }
}
