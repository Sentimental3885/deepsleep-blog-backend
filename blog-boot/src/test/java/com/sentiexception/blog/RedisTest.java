package com.sentiexception.blog;

import com.sentiexception.BlogBootApplication;
import com.sentiexception.infrastructure.redis.RedisClient;
import com.sentiexception.infrastructure.redis.RedisKeys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

@SpringBootTest(classes = BlogBootApplication.class)
public class RedisTest {

    private final RedisClient redisClient;

    @Autowired
    public RedisTest(RedisClient redisClient) {
        this.redisClient = redisClient;
    }

    @Test
    public void redisTest() {
        redisClient.set(
                RedisKeys.build("test"), "hello", Duration.ofSeconds(15)
        );
        String v = redisClient.get(RedisKeys.build("test"));
        String v2 = redisClient.get(RedisKeys.build("temp"));

        System.out.println(v);
        System.out.println(v2);
    }
}
