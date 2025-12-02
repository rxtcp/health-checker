package io.github.rxtcp.healthchecker.configuration;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.flyway.FlywayDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * Configures {@link DataSource} beans for the application.
 *
 * <p>Defines:</p>
 * <ul>
 *     <li>The primary application {@link DataSource}, backed by HikariCP and
 *     configured via {@code spring.datasource.hikari} properties.</li>
 *     <li>A separate {@link DataSource} dedicated to Flyway migrations,
 *     configured via {@code health-checker.flyway.hikari} and only created
 *     when Flyway is enabled.</li>
 * </ul>
 */
@Configuration
public class DataSourceConfig {

    /**
     * Creates the primary application {@link DataSource}.
     *
     * <p>The instance is built as a {@link HikariDataSource} and bound to
     * configuration properties with the prefix {@code spring.datasource.hikari}.</p>
     *
     * @param properties generic data source properties used to initialize the builder
     * @return the primary application {@link DataSource}
     */
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource applicationDataSource(DataSourceProperties properties) {
        return properties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    /**
     * Creates a {@link DataSource} dedicated to Flyway database migrations.
     *
     * <p>The bean:</p>
     * <ul>
     *     <li>is built as a {@link HikariDataSource},</li>
     *     <li>is configured via the {@code health-checker.flyway.hikari} properties,</li>
     *     <li>is marked as {@link FlywayDataSource} so Flyway uses it,</li>
     *     <li>is only created when {@code spring.flyway.enabled=true}.</li>
     * </ul>
     *
     * @param properties generic data source properties used to initialize the builder
     * @return the Flyway {@link DataSource}
     */
    @Bean
    @FlywayDataSource
    @ConditionalOnBooleanProperty(prefix = "spring.flyway", name = "enabled")
    @ConfigurationProperties("health-checker.flyway.hikari")
    public DataSource flywayDataSource(DataSourceProperties properties) {
        return properties
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }
}
