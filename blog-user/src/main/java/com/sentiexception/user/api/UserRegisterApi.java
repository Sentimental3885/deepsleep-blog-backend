package com.sentiexception.user.api;

import com.sentiexception.user.api.model.RegisterUserCommand;
import com.sentiexception.user.api.model.UserTokenInfo;

public interface UserRegisterApi {

    UserTokenInfo register(RegisterUserCommand command);

    void checkUsernameAvailable(String username);

}
