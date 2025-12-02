package io.github.rxtcp.healthchecker.configuration;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DataSourceConfigTest {

    @Test
    @DisplayName("applicationDataSource: builds a HikariDataSource from the given DataSourceProperties")
    void applicationDataSource_shouldBuildHikariDataSource() {
        // Given
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:h2:mem:appdb");
        properties.setUsername("sa");
        properties.setPassword("");
        DataSourceConfig config = new DataSourceConfig();

        // When
        DataSource dataSource = config.applicationDataSource(properties);

        // Then
        assertNotNull(dataSource);
        assertInstanceOf(HikariDataSource.class, dataSource);
    }

    @Test
    @DisplayName("flywayDataSource: builds a HikariDataSource from the given DataSourceProperties")
    void flywayDataSource_shouldBuildHikariDataSource() {
        // Given
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:h2:mem:appdb");
        properties.setUsername("sa");
        properties.setPassword("");
        DataSourceConfig config = new DataSourceConfig();

        // When
        DataSource dataSource = config.flywayDataSource(properties);

        // Then
        assertNotNull(dataSource);
        assertInstanceOf(HikariDataSource.class, dataSource);
    }
}
