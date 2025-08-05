package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class DatabaseConfig {

    // @Autowired
    // private Environment environment;

    @Bean
    public CommandLineRunner databaseConnectionChecker(DataSource dataSource) {
        return args -> {
            log.info("=== Database Connection Check ===");
            
            try (Connection connection = dataSource.getConnection()) {
                DatabaseMetaData metaData = connection.getMetaData();
                
                log.info("Database URL: {}", metaData.getURL());
                log.info("Database Product Name: {}", metaData.getDatabaseProductName());
                log.info("Database Product Version: {}", metaData.getDatabaseProductVersion());
                log.info("Driver Name: {}", metaData.getDriverName());
                log.info("Driver Version: {}", metaData.getDriverVersion());
                log.info("Connection is valid: {}", connection.isValid(5));
                
                // Check current schema
                String currentSchema = connection.getSchema();
                log.info("Current Schema: {}", currentSchema);
                
                // Check if schemas exist
                try (var stmt = connection.createStatement()) {
                    var rs = stmt.executeQuery("SELECT schema_name FROM information_schema.schemata WHERE schema_name IN ('iam', 'auth')");
                    log.info("Available schemas (iam, auth):");
                    while (rs.next()) {
                        log.info("  - {}", rs.getString("schema_name"));
                    }
                }
                
                log.info("=== Database Connection Check Completed ===");
                
            } catch (SQLException e) {
                log.error("Database connection failed: {}", e.getMessage(), e);
                throw new RuntimeException("Database connection failed", e);
            }
        };
    }
} 