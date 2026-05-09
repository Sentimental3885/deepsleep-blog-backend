package com.sentiexception.blog;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.sentiexception.auth.config.WebConfig;
import com.sentiexception.auth.interceptor.AdminRoleInterceptor;
import com.sentiexception.auth.interceptor.JwtAuthenticationInterceptor;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.content.article.controller.ArticleController;
import com.sentiexception.content.article.domain.entity.Article;
import com.sentiexception.content.article.domain.enums.ArticleStatus;
import com.sentiexception.content.article.domain.enums.ArticleVisibility;
import com.sentiexception.content.article.mapper.ArticleMapper;
import com.sentiexception.content.article.service.impl.ArticleServiceImpl;
import com.sentiexception.content.category.api.CategoryApi;
import com.sentiexception.content.category.domain.entity.Category;
import com.sentiexception.content.tag.api.TagApi;
import com.sentiexception.content.tag.domain.entity.Tag;
import com.sentiexception.framework.exception.GlobalExceptionHandler;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @BeforeEach
    void setUp() {
        reset(jwtTokenUtils, tokenRedisOperator, userAuthApi, articleMapper, categoryApi, tagApi);

        when(jwtTokenUtils.parse("valid-access-token"))
                .thenReturn(new JwtPayload(USER_ID, UserRole.USER.getCode(), TOKEN_VERSION));
        when(userAuthApi.loadTokenById(USER_ID))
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
                        post("/api/articles/drafts")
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

    private String json(Object body) {
        return objectMapper.writeValueAsString(body);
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
            WebConfig.class,
            JwtAuthenticationInterceptor.class,
            AdminRoleInterceptor.class,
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
    }
}
