package com.cosmosboard.gohealth.config.initializer;

import com.cosmosboard.gohealth.TestConstants;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

@TestConfiguration
public class PostgresqlInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    @Container
    private static final PostgreSQLContainer<?> SQL_CONTAINER;

    static {
        SQL_CONTAINER = new PostgreSQLContainer<>("postgres:14")
                        .withUsername("postgres")
                        .withPassword("secret")
                        .withInitScript("db.sql")
                        .withCreateContainerCmdModifier(cmd -> cmd.withName("SQL_CONTAINER"))
                        .withDatabaseName("gohealth")
                        .withStartupTimeout(TestConstants.CONTAINER_WAIT_TIMEOUT);
    }

    @Override
    public void initialize(final ConfigurableApplicationContext configurableApplicationContext) {
        SQL_CONTAINER.start();
        TestPropertyValues.of(
                "spring.datasource.url=" + SQL_CONTAINER.getJdbcUrl(),
                "spring.datasource.username=" + SQL_CONTAINER.getUsername(),
                "spring.datasource.password=" + SQL_CONTAINER.getPassword()
        ).applyTo(configurableApplicationContext.getEnvironment());
    }
}