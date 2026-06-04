package com.sentiexception.infrastructure.code.store.redis;

import com.sentiexception.infrastructure.code.store.CodeScene;
import com.sentiexception.infrastructure.redis.RedisKeys;

public class CodeRedisKeys extends RedisKeys {
    /**
     * 验证码key 格式：db:{channel}:{sceneName}:code:{targetHash}
     * @param targetHash 哈希加密的手机号或邮箱
     */
    public static String codeKey(CodeScene scene, String targetHash) {
        return build(scene.channel(), scene.sceneName(), "code", targetHash);
    }

    /**
     * 发送间隔锁key 格式：db:{channel}:{sceneName}:interval:{targetHash}
     */
    public static String intervalKey(CodeScene scene, String targetHash) {
        return build(scene.channel(), scene.sceneName(), "interval", targetHash);
    }

    /**
     * 失败次数锁key 格式：db:{channel}:{sceneName}:fail:{targetHash}
     */
    public static String failKey(CodeScene scene, String targetHash) {
        return build(scene.channel(), scene.sceneName(), "fail", targetHash);
    }
}
