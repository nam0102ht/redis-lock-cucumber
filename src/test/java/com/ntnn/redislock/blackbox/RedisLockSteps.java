package com.ntnn.redislock.blackbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import com.ntnn.redislock.RedisLockService;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisLockSteps {

    @Autowired
    private RedisLockService redisLockService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final Map<String, Boolean> acquisitionResults = new HashMap<>();
    private final Map<String, Boolean> releaseResults = new HashMap<>();

    @Before
    public void clearDemoLocks() {
        redisTemplate.delete(redisTemplate.keys("demo:lock:*"));
        acquisitionResults.clear();
        releaseResults.clear();
    }

    @Given("lock {string} is free")
    public void lockIsFree(String lockName) {
        redisTemplate.delete(redisLockService.key(lockName));
        assertThat(redisLockService.currentOwner(lockName)).isNull();
    }

    @When("owner {string} tries to acquire lock {string} for {int} milliseconds")
    public void ownerTriesToAcquireLockForMilliseconds(String owner, String lockName, int ttlMillis) {
        boolean acquired = redisLockService.tryAcquire(lockName, owner, Duration.ofMillis(ttlMillis));
        acquisitionResults.put(owner, acquired);
    }

    @When("owner {string} releases lock {string}")
    public void ownerReleasesLock(String owner, String lockName) {
        boolean released = redisLockService.release(lockName, owner);
        releaseResults.put(owner, released);
    }

    @When("{int} milliseconds pass")
    public void millisecondsPass(int millis) throws InterruptedException {
        Thread.sleep(millis);
    }

    @Then("owner {string} should acquire the lock")
    public void ownerShouldAcquireTheLock(String owner) {
        assertThat(acquisitionResults).containsEntry(owner, true);
    }

    @Then("owner {string} should not acquire the lock")
    public void ownerShouldNotAcquireTheLock(String owner) {
        assertThat(acquisitionResults).containsEntry(owner, false);
    }

    @Then("owner {string} should release the lock")
    public void ownerShouldReleaseTheLock(String owner) {
        assertThat(releaseResults).containsEntry(owner, true);
    }

    @Then("owner {string} should not release the lock")
    public void ownerShouldNotReleaseTheLock(String owner) {
        assertThat(releaseResults).containsEntry(owner, false);
    }

    @Then("lock {string} should be owned by {string}")
    public void lockShouldBeOwnedBy(String lockName, String owner) {
        assertThat(redisLockService.currentOwner(lockName)).isEqualTo(owner);
    }

    @Then("lock {string} should be free")
    public void lockShouldBeFree(String lockName) {
        assertThat(redisLockService.currentOwner(lockName)).isNull();
    }
}
