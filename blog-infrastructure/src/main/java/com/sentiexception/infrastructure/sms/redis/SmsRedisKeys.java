package com.sentiexception.infrastructure.sms.redis;

import com.sentiexception.infrastructure.redis.RedisKeys;
import com.sentiexception.infrastructure.sms.api.SmsScene;

public class SmsRedisKeys extends RedisKeys {

    /**
     * 验证码key 格式：cp:sms:{bizName}:code:{phoneHash}
     * @param phoneHash 哈希加密的手机号，可以使用
     */
    public static String codeKey(SmsScene smsScene, String phoneHash) {
        return build("sms", smsScene.name(), "code", phoneHash);
    }

    /**
     * 验证成功凭证key 格式：cp:sms:{bizName}:tokenHash:{tokenHash}
     */
    public static String tokenKey(SmsScene smsScene, String tokenHash) {
        return build("sms", smsScene.name(), "tokenHash", tokenHash);
    }

    /**
     * 发送间隔锁key 格式：cp:sms:{bizName}:interval:{phoneHash}
     */
    public static String intervalKey(SmsScene smsScene, String phoneHash) {
        return build("sms", smsScene.name(), "interval", phoneHash);
    }

    /**
     * 失败次数锁key 格式：cp:sms:{bizName}:fail:{phoneHash}
     */
    public static String failKey(SmsScene smsScene, String phoneHash) {
        return build("sms", smsScene.name(), "fail", phoneHash);
    }

}
