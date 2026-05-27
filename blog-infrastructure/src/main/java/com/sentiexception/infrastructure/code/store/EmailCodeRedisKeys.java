package com.sentiexception.infrastructure.code.store;

import com.sentiexception.infrastructure.code.email.api.EmailCodeScene;
import com.sentiexception.infrastructure.redis.RedisKeys;

public class EmailCodeRedisKeys extends RedisKeys {
    /**
     * 验证码key 格式：cp:email:{bizName}:code:{emailHash}
     * @param emailHash 哈希加密的邮箱
     */
    public static String codeKey(EmailCodeScene emailCodeScene, String emailHash) {
        return build("email", emailCodeScene.name(), "code", emailHash);
    }

    /**
     * 发送间隔锁key 格式：cp:email:{bizName}:interval:{emailHash}
     */
    public static String intervalKey(EmailCodeScene emailCodeScene, String emailHash) {
        return build("email", emailCodeScene.name(), "interval", emailHash);
    }

    /**
     * 失败次数锁key 格式：cp:email:{bizName}:fail:{emailHash}
     */
    public static String failKey(EmailCodeScene emailCodeScene, String emailHash) {
        return build("email", emailCodeScene.name(), "fail", emailHash);
    }
}
