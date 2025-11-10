package com.cosmosboard.gohealth.config.initializer;

import com.cosmosboard.gohealth.TestConstants;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;

@TestConfiguration
public class RedisInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    public static int redisPort = 6379;
    private static final String REDIS_LOG_REGEX = ".*Ready to accept connections.*";

    @Container
    public static final GenericContainer<?> redisContainer = new GenericContainer<>("redis:6.2-alpine")
        .withExposedPorts(redisPort)
        .withStartupTimeout(TestConstants.CONTAINER_WAIT_TIMEOUT)
        .waitingFor(Wait.forLogMessage(REDIS_LOG_REGEX, 1))
        .withReuse(true);

    static {
        redisContainer.start();
    }

    @Override
    public void initialize(final ConfigurableApplicationContext configurableApplicationContext) {
        TestPropertyValues.of(
            "spring.rabbitmq.host=" + redisContainer.getContainerIpAddress(),
            "spring.rabbitmq.port=" + redisContainer.getMappedPort(redisPort)
        ).applyTo(configurableApplicationContext.getEnvironment());
    }
}
