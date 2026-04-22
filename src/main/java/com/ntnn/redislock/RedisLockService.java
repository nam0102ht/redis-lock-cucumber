package com.ntnn.redislock;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.springframework.data.redis.connection.RedisStringCommands.SetOption;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisLockService {

    private static final String KEY_PREFIX = "demo:lock:";

    private static final DefaultRedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
            """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            end
            return 0
            """,
            Long.class);

    private final StringRedisTemplate redisTemplate;

    public RedisLockService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean tryAcquire(String lockName, String owner, Duration ttl) {
        validate(lockName, owner, ttl);
        byte[] key = key(lockName).getBytes(StandardCharsets.UTF_8);
        byte[] value = owner.getBytes(StandardCharsets.UTF_8);

        RedisCallback<Boolean> callback = connection -> connection.stringCommands()
                .set(key, value, Expiration.from(ttl), SetOption.SET_IF_ABSENT);
        Boolean acquired = redisTemplate.execute(callback);
        return Boolean.TRUE.equals(acquired);
    }

    public boolean release(String lockName, String owner) {
        Objects.requireNonNull(owner, "owner must not be null");
        Long released = redisTemplate.execute(RELEASE_SCRIPT, List.of(key(lockName)), owner);
        return Long.valueOf(1L).equals(released);
    }

    public String currentOwner(String lockName) {
        return redisTemplate.opsForValue().get(key(lockName));
    }

    public String key(String lockName) {
        Objects.requireNonNull(lockName, "lockName must not be null");
        if (lockName.isBlank()) {
            throw new IllegalArgumentException("lockName must not be blank");
        }
        return KEY_PREFIX + lockName;
    }

    private void validate(String lockName, String owner, Duration ttl) {
        key(lockName);
        Objects.requireNonNull(owner, "owner must not be null");
        Objects.requireNonNull(ttl, "ttl must not be null");
        if (owner.isBlank()) {
            throw new IllegalArgumentException("owner must not be blank");
        }
        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
    }
}
