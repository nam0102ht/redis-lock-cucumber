package com.ntnn.redislock.test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Duration;

import com.ntnn.redislock.RedisLockService;
import org.junit.jupiter.api.Test;

class RedisLockServiceTest {

    @Test
    void rejectsBlankLockName() {
        RedisLockService service = new RedisLockService(null);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.tryAcquire(" ", "worker-a", Duration.ofSeconds(1)))
                .withMessage("lockName must not be blank");
    }

    @Test
    void rejectsNonPositiveTtl() {
        RedisLockService service = new RedisLockService(null);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.tryAcquire("invoice-sync", "worker-a", Duration.ZERO))
                .withMessage("ttl must be positive");
    }
}
