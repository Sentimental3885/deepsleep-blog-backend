package com.sentiexception.auth.dto;

import com.sentiexception.user.api.model.RegisterUserCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * username and password register request
 */
public record UPRegisterRequest(

        @NotBlank(message = "用户名不能为空")
        @Size(min = 8, max = 20, message = "用户名长度必须在8到20个字符之间")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度必须在6到32个字符之间")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*?&._-]+$",
                message = "密码必须至少包含字母和数字，且只能包含字母、数字和常见特殊字符"
        )
        String password
) {
        public RegisterUserCommand toRegisterCommand() {
                return new RegisterUserCommand(username, password);
        }
}