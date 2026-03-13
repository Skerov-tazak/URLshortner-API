package io.urls;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

public class DbContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    public PostgreSQLContainer<?> container;

    public void initialize(@NotNull ConfigurableApplicationContext configurableApplicationContext) {
        String useTestContainer = configurableApplicationContext.getEnvironment().getProperty("test.use-testcontainer", "true");
        if ("true".equalsIgnoreCase(useTestContainer)) {
            try {
                container = new PostgreSQLContainer<>("postgres:13.5");
                container.start();
                setupPostgreSQLProperties(configurableApplicationContext);
            } catch (Exception e) {
                // If Docker is not available, we can fallback to properties if they are already set
                // or just let it fail later if no DB is available.
                System.err.println("Failed to start Testcontainer: " + e.getMessage());
            }
        }
    }

    private void setupPostgreSQLProperties(ConfigurableApplicationContext configurableApplicationContext) {
        TestPropertyValues.of(
                "spring.datasource.url=" + container.getJdbcUrl(),
                "spring.datasource.username=" + container.getUsername(),
                "spring.datasource.password=" + container.getPassword()
        ).applyTo(configurableApplicationContext.getEnvironment());
    }
}

