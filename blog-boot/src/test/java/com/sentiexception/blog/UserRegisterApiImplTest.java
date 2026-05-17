package com.sentiexception.blog;

import com.sentiexception.user.api.impl.UserRegisterApiImpl;
import com.sentiexception.user.api.model.RegisterUserCommand;
import com.sentiexception.user.api.model.UserTokenInfo;
import com.sentiexception.user.domain.entity.User;
import com.sentiexception.user.mapper.UserMapper;
import com.sentiexception.user.mapper.UserProfileMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserRegisterApiImplTest {

    @Test
    void registerShouldReturnInitialTokenVersion() {
        UserMapper userMapper = mock(UserMapper.class);
        UserProfileMapper userProfileMapper = mock(UserProfileMapper.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UserRegisterApiImpl registerApi = new UserRegisterApiImpl(
                userMapper,
                userProfileMapper,
                passwordEncoder
        );

        when(userMapper.exists(any())).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-password");
        doAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        }).when(userMapper).insert(any(User.class));

        UserTokenInfo tokenInfo = registerApi.register(
                new RegisterUserCommand("new_user_1", "Password1")
        );

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(userCaptor.capture());
        assertThat(userCaptor.getValue().getTokenVersion()).isEqualTo(1);
        assertThat(tokenInfo.tokenVersion()).isEqualTo(1);
    }
}
