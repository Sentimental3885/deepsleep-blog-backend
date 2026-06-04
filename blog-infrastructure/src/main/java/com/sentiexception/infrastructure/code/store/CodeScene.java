package com.sentiexception.infrastructure.code.store;

public interface CodeScene {
    String channel();
    String sceneName();

    enum Channel {
        sms, email
    }
}
