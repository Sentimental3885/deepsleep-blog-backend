package com.sentiexception.blog;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.sentiexception.auth.config.AuthWebConfig;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.framework.exception.GlobalExceptionHandler;
import com.sentiexception.infrastructure.file.model.UploadFile;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.model.UserAuthInfo;
import com.sentiexception.user.controller.UserController;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.domain.entity.UserProfile;
import com.sentiexception.user.domain.enums.Gender;
import com.sentiexception.user.domain.enums.UserRole;
import com.sentiexception.user.domain.enums.UserStatus;
import com.sentiexception.user.image.ImageFileProperties;
import com.sentiexception.user.image.ImageFileStorage;
import com.sentiexception.user.mapper.UserMapper;
import com.sentiexception.user.mapper.UserProfileMapper;
import com.sentiexception.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.unit.DataSize;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = UserProfileIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
class UserProfileIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenUtils jwtTokenUtils;

    @Autowired
    private TokenRedisOperator tokenRedisOperator;

    @Autowired
    private UserAuthApi userAuthApi;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private FileStorage fileStorage;

    @BeforeEach
    void setUp() {
        reset(jwtTokenUtils, tokenRedisOperator, userAuthApi, userMapper, userProfileMapper, fileStorage);
    }

    @Test
    void shouldReturnCurrentUserProfile() throws Exception {
        LocalDateTime createdAt = LocalDateTime.of(2026, 5, 13, 9, 30);

        when(jwtTokenUtils.parse("access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.USER.getCode(), 3));
        when(userAuthApi.loadAuthInfoById(1L))
                .thenReturn(Optional.of(new UserAuthInfo(
                        1L,
                        "alice",
                        "encoded-password",
                        UserRole.USER,
                        UserStatus.NORMAL,
                        3
                )));
        when(tokenRedisOperator.getTokenVersion(1L)).thenReturn(Optional.of(3));
        when(userMapper.selectById(1L)).thenReturn(User.builder()
                .id(1L)
                .username("alice")
                .role(UserRole.USER)
                .status(UserStatus.NORMAL)
                .createdAt(createdAt)
                .build());
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .userId(1L)
                .nickname("Alice")
                .avatarKey("avatars/alice.png")
                .backgroundImageKey("backgrounds/alice.png")
                .bio("hello")
                .build());
        when(fileStorage.getUrl("avatars/alice.png")).thenReturn("https://cdn/avatars/alice.png");
        when(fileStorage.getUrl("backgrounds/alice.png")).thenReturn("https://cdn/backgrounds/alice.png");

        mockMvc.perform(
                        get("/users/me")
                                .header("token", "access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.nickname").value("Alice"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://cdn/avatars/alice.png"))
                .andExpect(jsonPath("$.data.backgroundImageUrl").value("https://cdn/backgrounds/alice.png"))
                .andExpect(jsonPath("$.data.bio").value("hello"))
                .andExpect(jsonPath("$.data.role").value(UserRole.USER.getCode()))
                .andExpect(jsonPath("$.data.status").value(UserStatus.NORMAL.getCode()))
                .andExpect(jsonPath("$.data.createdAt").value("2026-05-13T09:30:00"));
    }

    @Test
    void shouldUpdateCurrentUserProfile() throws Exception {
        LocalDateTime createdAt = LocalDateTime.of(2026, 5, 13, 9, 30);

        when(jwtTokenUtils.parse("access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.USER.getCode(), 3));
        when(userAuthApi.loadAuthInfoById(1L))
                .thenReturn(Optional.of(new UserAuthInfo(
                        1L,
                        "alice",
                        "encoded-password",
                        UserRole.USER,
                        UserStatus.NORMAL,
                        3
                )));
        when(tokenRedisOperator.getTokenVersion(1L)).thenReturn(Optional.of(3));
        when(userProfileMapper.updateById(any(UserProfile.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(User.builder()
                .id(1L)
                .username("alice")
                .role(UserRole.USER)
                .status(UserStatus.NORMAL)
                .createdAt(createdAt)
                .build());
        when(userProfileMapper.selectOne(any()))
                .thenReturn(UserProfile.builder()
                        .id(10L)
                        .userId(1L)
                        .nickname("Alice")
                        .avatarKey("avatars/alice.png")
                        .backgroundImageKey("backgrounds/alice.png")
                        .bio("hello")
                        .gender(Gender.UNKNOWN)
                        .build())
                .thenReturn(UserProfile.builder()
                        .id(10L)
                .userId(1L)
                .nickname("Alice Updated")
                .avatarKey("avatars/alice.png")
                .backgroundImageKey("backgrounds/alice.png")
                .bio("new bio")
                .gender(Gender.FEMALE)
                .build());
        when(fileStorage.getUrl("avatars/alice.png")).thenReturn("https://cdn/avatars/alice.png");
        when(fileStorage.getUrl("backgrounds/alice.png")).thenReturn("https://cdn/backgrounds/alice.png");

        mockMvc.perform(
                        put("/users/me/profile")
                                .header("token", "access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "nickname": "Alice Updated",
                                          "bio": "new bio",
                                          "gender": 2
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.username").value("alice"))
                .andExpect(jsonPath("$.data.nickname").value("Alice Updated"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://cdn/avatars/alice.png"))
                .andExpect(jsonPath("$.data.backgroundImageUrl").value("https://cdn/backgrounds/alice.png"))
                .andExpect(jsonPath("$.data.bio").value("new bio"))
                .andExpect(jsonPath("$.data.role").value(UserRole.USER.getCode()))
                .andExpect(jsonPath("$.data.status").value(UserStatus.NORMAL.getCode()))
                .andExpect(jsonPath("$.data.createdAt").value("2026-05-13T09:30:00"));

        verify(userProfileMapper).updateById(any(UserProfile.class));
    }

    @Test
    void shouldReturnPublicUserProfileWithoutToken() throws Exception {
        LocalDateTime createdAt = LocalDateTime.of(2026, 5, 13, 9, 30);

        when(userMapper.selectById(2L)).thenReturn(User.builder()
                .id(2L)
                .username("author")
                .role(UserRole.USER)
                .status(UserStatus.NORMAL)
                .createdAt(createdAt)
                .build());
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .id(20L)
                .userId(2L)
                .nickname("Author")
                .avatarKey("avatars/author.png")
                .backgroundImageKey("backgrounds/author.png")
                .bio("author bio")
                .gender(Gender.UNKNOWN)
                .build());
        when(fileStorage.getUrl("avatars/author.png")).thenReturn("https://cdn/avatars/author.png");
        when(fileStorage.getUrl("backgrounds/author.png")).thenReturn("https://cdn/backgrounds/author.png");

        mockMvc.perform(get("/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.username").value("author"))
                .andExpect(jsonPath("$.data.nickname").value("Author"))
                .andExpect(jsonPath("$.data.avatarUrl").value("https://cdn/avatars/author.png"))
                .andExpect(jsonPath("$.data.backgroundImageUrl").value("https://cdn/backgrounds/author.png"))
                .andExpect(jsonPath("$.data.bio").value("author bio"))
                .andExpect(jsonPath("$.data.createdAt").value("2026-05-13T09:30:00"))
                .andExpect(jsonPath("$.data.role").doesNotExist())
                .andExpect(jsonPath("$.data.status").doesNotExist());
    }

    @Test
    void shouldUpdateCurrentUserAvatar() throws Exception {
        stubAuthenticatedUser(1L);
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .id(10L)
                .userId(1L)
                .nickname("Alice")
                .avatarKey("avatars/old.png")
                .backgroundImageKey("backgrounds/old.png")
                .bio("hello")
                .gender(Gender.UNKNOWN)
                .build());
        when(userProfileMapper.updateById(any(UserProfile.class))).thenReturn(1);
        when(fileStorage.getUrl(anyString())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        multipart("/users/me/avatar")
                                .file(pngAvatar("avatar"))
                                .with(request -> {
                                    request.setMethod("PUT");
                                    return request;
                                })
                                .header("token", "access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.avatarKey").value(startsWith("avatars/1/")))
                .andExpect(jsonPath("$.data.avatarUrl").value(startsWith("https://cdn/avatars/1/")));

        ArgumentCaptor<UploadFile> uploadCaptor = ArgumentCaptor.forClass(UploadFile.class);
        verify(fileStorage).storage(uploadCaptor.capture());
        assertEquals("image/png", uploadCaptor.getValue().contentType());
        assertTrue(uploadCaptor.getValue().objectKey().startsWith("avatars/1/"));
        assertTrue(uploadCaptor.getValue().objectKey().endsWith(".png"));

        ArgumentCaptor<UserProfile> profileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileMapper).updateById(profileCaptor.capture());
        UserProfile updateProfile = profileCaptor.getValue();
        assertEquals(10L, updateProfile.getId());
        assertTrue(updateProfile.getAvatarKey().startsWith("avatars/1/"));
        assertNotNull(updateProfile.getUpdatedAt());
    }

    @Test
    void shouldUpdateCurrentUserBackgroundImage() throws Exception {
        stubAuthenticatedUser(1L);
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .id(10L)
                .userId(1L)
                .nickname("Alice")
                .avatarKey("avatars/old.png")
                .backgroundImageKey("backgrounds/old.png")
                .bio("hello")
                .gender(Gender.UNKNOWN)
                .build());
        when(userProfileMapper.updateById(any(UserProfile.class))).thenReturn(1);
        when(fileStorage.getUrl(anyString())).thenAnswer(invocation -> "https://cdn/" + invocation.getArgument(0));

        mockMvc.perform(
                        multipart("/users/me/background-image")
                                .file(pngAvatar("backgroundImage"))
                                .with(request -> {
                                    request.setMethod("PUT");
                                    return request;
                                })
                                .header("token", "access-token")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()))
                .andExpect(jsonPath("$.data.backgroundImageKey").value(startsWith("backgrounds/1/")))
                .andExpect(jsonPath("$.data.backgroundImageUrl").value(startsWith("https://cdn/backgrounds/1/")));

        ArgumentCaptor<UploadFile> uploadCaptor = ArgumentCaptor.forClass(UploadFile.class);
        verify(fileStorage).storage(uploadCaptor.capture());
        assertEquals("image/png", uploadCaptor.getValue().contentType());
        assertTrue(uploadCaptor.getValue().objectKey().startsWith("backgrounds/1/"));
        assertTrue(uploadCaptor.getValue().objectKey().endsWith(".png"));

        ArgumentCaptor<UserProfile> profileCaptor = ArgumentCaptor.forClass(UserProfile.class);
        verify(userProfileMapper).updateById(profileCaptor.capture());
        UserProfile updateProfile = profileCaptor.getValue();
        assertEquals(10L, updateProfile.getId());
        assertTrue(updateProfile.getBackgroundImageKey().startsWith("backgrounds/1/"));
        assertNotNull(updateProfile.getUpdatedAt());
    }

    @Test
    void shouldRejectAvatarWhenContentTypeDoesNotMatchImageBody() throws Exception {
        stubAuthenticatedUser(1L);
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .id(10L)
                .userId(1L)
                .build());

        MockMultipartFile avatar = new MockMultipartFile(
                "avatar",
                "avatar.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                pngBytes()
        );

        mockMvc.perform(
                        multipart("/users/me/avatar")
                                .file(avatar)
                                .with(request -> {
                                    request.setMethod("PUT");
                                    return request;
                                })
                                .header("token", "access-token")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BizCode.USER_IMAGE_FILE_TYPE_NOT_SUPPORT.getCode()));

        verify(fileStorage, never()).storage(any());
        verify(userProfileMapper, never()).updateById(any(UserProfile.class));
    }

    @Test
    void shouldNotUpdateAvatarWhenUploadFails() throws Exception {
        stubAuthenticatedUser(1L);
        when(userProfileMapper.selectOne(any())).thenReturn(UserProfile.builder()
                .id(10L)
                .userId(1L)
                .build());
        doThrow(new RuntimeException("upload failed")).when(fileStorage).storage(any(UploadFile.class));

        mockMvc.perform(
                        multipart("/users/me/avatar")
                                .file(pngAvatar("avatar"))
                                .with(request -> {
                                    request.setMethod("PUT");
                                    return request;
                                })
                                .header("token", "access-token")
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(BizCode.USER_IMAGE_UPLOAD_FAILED.getCode()));

        verify(userProfileMapper, never()).updateById(any(UserProfile.class));
    }

    private void stubAuthenticatedUser(Long userId) {
        when(jwtTokenUtils.parse("access-token"))
                .thenReturn(new JwtPayload(userId, UserRole.USER.getCode(), 3));
        when(userAuthApi.loadAuthInfoById(userId))
                .thenReturn(Optional.of(new UserAuthInfo(
                        userId,
                        "alice",
                        "encoded-password",
                        UserRole.USER,
                        UserStatus.NORMAL,
                        3
                )));
        when(tokenRedisOperator.getTokenVersion(userId)).thenReturn(Optional.of(3));
    }

    private MockMultipartFile pngAvatar(String name) {
        return new MockMultipartFile(
                name,
                "avatar.png",
                MediaType.IMAGE_PNG_VALUE,
                pngBytes()
        );
    }

    private byte[] pngBytes() {
        return new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x00
        };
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
            UserController.class,
            UserServiceImpl.class,
            ImageFileStorage.class,
            AuthWebConfig.class,
            com.sentiexception.auth.interceptor.JwtAuthenticationInterceptor.class,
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
        UserMapper userMapper() {
            return Mockito.mock(UserMapper.class);
        }

        @Bean
        UserProfileMapper userProfileMapper() {
            return Mockito.mock(UserProfileMapper.class);
        }

        @Bean
        FileStorage fileStorage() {
            return Mockito.mock(FileStorage.class);
        }

        @Bean
        ImageFileProperties imageFileProperties() {
            return new ImageFileProperties(DataSize.ofMegabytes(2));
        }
    }
}
