package com.ntnn.redislock.blackbox;

import com.ntnn.redislock.RedisLockApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = RedisLockApplication.class)
public class CucumberSpringConfiguration {
}
