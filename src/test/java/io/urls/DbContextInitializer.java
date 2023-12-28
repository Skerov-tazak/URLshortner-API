package io.urls;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

public class DbContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    public PostgreSQLContainer<?> container;

    public void initialize(@NotNull ConfigurableApplicationContext configurableApplicationContext) {
        container = new PostgreSQLContainer<>("postgres:13.5");
        container.start();
        setupPostgreSQLProperties(configurableApplicationContext);
    }

    private void setupPostgreSQLProperties(ConfigurableApplicationContext configurableApplicationContext) {
        TestPropertyValues.of(
                "spring.datasource.url=" + container.getJdbcUrl(),
                "spring.datasource.username=" + container.getUsername(),
                "spring.datasource.password=" + container.getPassword()
        ).applyTo(configurableApplicationContext.getEnvironment());
    }
}

