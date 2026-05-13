package com.sentiexception.blog;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentiexception.auth.config.WebConfig;
import com.sentiexception.auth.controller.AuthController;
import com.sentiexception.auth.controller.PingController;
import com.sentiexception.auth.service.impl.AuthServiceImpl;
import com.sentiexception.common.exception.BizCode;
import com.sentiexception.framework.exception.GlobalExceptionHandler;
import com.sentiexception.infrastructure.jwt.api.JwtPayload;
import com.sentiexception.infrastructure.jwt.api.JwtTokenUtils;
import com.sentiexception.infrastructure.jwt.redis.TokenRedisOperator;
import com.sentiexception.user.api.UserAuthApi;
import com.sentiexception.user.api.UserRegisterApi;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AuthFlowIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private UserRegisterApi userRegisterApi;

    @Autowired
    private UserAuthApi userAuthApi;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenUtils jwtTokenUtils;

    @Autowired
    private TokenRedisOperator tokenRedisOperator;

    private AtomicInteger tokenVersion;

    @BeforeEach
    void setUp() {
        reset(userRegisterApi, userAuthApi, passwordEncoder, jwtTokenUtils, tokenRedisOperator);
        tokenVersion = new AtomicInteger(1);

        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtTokenUtils.generateAccessToken(any())).thenReturn("new-access-token");
        when(jwtTokenUtils.generateRefreshToken()).thenReturn("new-refresh-token");

        doNothing().when(tokenRedisOperator).storeRefreshToken(anyLong(), anyString());
        doNothing().when(tokenRedisOperator).storeTokenVersion(anyLong(), anyInt());
        doNothing().when(tokenRedisOperator).deleteTokenVersionCache(anyLong());
    }

    @Test
    void refreshShouldRejectInvalidRefreshToken() throws Exception {
        when(tokenRedisOperator.consumeRefreshToken("bad-refresh-token")).thenReturn(null);

        mockMvc.perform(
                        post("/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of("refreshToken", "bad-refresh-token")))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_INVALID_REFRESH_TOKEN.getCode()));
    }

    @Test
    void publicApiShouldBypassAuthentication() throws Exception {
        mockMvc.perform(get("/ping/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        verifyNoInteractions(jwtTokenUtils, userAuthApi, tokenRedisOperator);
    }

    @Test
    void logoutAllShouldInvalidateOldAccessToken() throws Exception {
        when(tokenRedisOperator.consumeRefreshToken("refresh-token-1")).thenReturn(1L);
        doAnswer(invocation -> {
            tokenVersion.incrementAndGet();
            return null;
        }).when(userAuthApi).incrTokenVersion(1L);

        when(jwtTokenUtils.parse("old-access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.USER.getCode(), 1));
        when(userAuthApi.loadAuthInfoById(1L))
                .thenAnswer(invocation -> Optional.of(normalUser(tokenVersion.get())));
        when(tokenRedisOperator.getTokenVersion(1L)).thenReturn(Optional.empty());
        when(userAuthApi.getTokenVersion(1L))
                .thenAnswer(invocation -> Optional.of(tokenVersion.get()));

        mockMvc.perform(
                        post("/auth/logout-all")
                                .header("token", "old-access-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of("refreshToken", "refresh-token-1")))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(BizCode.OK.getCode()));

        mockMvc.perform(
                        get("/ping/auth")
                                .header("token", "old-access-token")
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_TOKEN_VERSION_EXPIRED.getCode()));

        verify(tokenRedisOperator).deleteTokenVersionCache(1L);
        verify(tokenRedisOperator).storeTokenVersion(1L, 2);
    }

    @Test
    void bannedUserShouldBeRejectedOnLogin() throws Exception {
        when(userAuthApi.loadAuthInfoByUsername("banned_user"))
                .thenReturn(Optional.of(bannedUser(tokenVersion.get())));

        mockMvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of(
                                        "username", "banned_user",
                                        "password", "Password1"
                                )))
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_USER_NOT_AVAILABLE.getCode()));
    }

    @Test
    void bannedUserShouldBeRejectedOnRefreshAndProtectedApi() throws Exception {
        when(tokenRedisOperator.consumeRefreshToken("banned-refresh-token")).thenReturn(1L);
        when(userAuthApi.loadAuthInfoById(1L))
                .thenReturn(Optional.of(bannedUser(tokenVersion.get())));
        when(jwtTokenUtils.parse("banned-access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.USER.getCode(), 1));

        mockMvc.perform(
                        post("/auth/refresh")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json(Map.of("refreshToken", "banned-refresh-token")))
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_USER_NOT_AVAILABLE.getCode()));

        mockMvc.perform(
                        get("/ping/auth")
                                .header("token", "banned-access-token")
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_USER_NOT_AVAILABLE.getCode()));
    }

    @Test
    void adminApiShouldRejectNonAdminUser() throws Exception {
        when(jwtTokenUtils.parse("user-access-token"))
                .thenReturn(new JwtPayload(1L, UserRole.USER.getCode(), 1));
        when(userAuthApi.loadAuthInfoById(1L))
                .thenReturn(Optional.of(normalUser(tokenVersion.get())));
        when(tokenRedisOperator.getTokenVersion(1L))
                .thenReturn(Optional.of(tokenVersion.get()));

        mockMvc.perform(
                        get("/ping/admin")
                                .header("token", "user-access-token")
                )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(BizCode.AUTH_ADMIN_REQUIRED.getCode()));
    }

    private String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    private UserAuthInfo normalUser(int version) {
        return new UserAuthInfo(
                1L,
                "normal_user",
                "encoded-password",
                UserRole.USER,
                UserStatus.NORMAL,
                version
        );
    }

    private UserAuthInfo bannedUser(int version) {
        return new UserAuthInfo(
                1L,
                "banned_user",
                "encoded-password",
                UserRole.USER,
                UserStatus.BANNED,
                version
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
            AuthController.class,
            PingController.class,
            AuthServiceImpl.class,
            WebConfig.class,
            com.sentiexception.auth.interceptor.JwtAuthenticationInterceptor.class,
            GlobalExceptionHandler.class,
            MockBeansConfig.class
    })
    static class TestApplication {
    }

    @TestConfiguration
    static class MockBeansConfig {

        @Bean
        UserRegisterApi userRegisterApi() {
            return Mockito.mock(UserRegisterApi.class);
        }

        @Bean
        UserAuthApi userAuthApi() {
            return Mockito.mock(UserAuthApi.class);
        }

        @Bean
        PasswordEncoder passwordEncoder() {
            return Mockito.mock(PasswordEncoder.class);
        }

        @Bean
        JwtTokenUtils jwtTokenUtils() {
            return Mockito.mock(JwtTokenUtils.class);
        }

        @Bean
        TokenRedisOperator tokenRedisOperator() {
            return Mockito.mock(TokenRedisOperator.class);
        }
    }
}
