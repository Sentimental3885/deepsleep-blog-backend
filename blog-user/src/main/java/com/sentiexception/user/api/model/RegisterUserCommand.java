package com.sentiexception.user.api.model;

import lombok.NonNull;

public record RegisterUserCommand (
        @NonNull String username,
        @NonNull String password
) {
}
