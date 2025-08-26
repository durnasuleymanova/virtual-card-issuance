package com.nium.virtual.card.issuance.component;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@SpringBootTest
@ContextConfiguration(initializers = AbstractIntegrationTest.Initializer.class)
public abstract class AbstractIntegrationTest {

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        private static final String LOCAL_URL = "jdbc:postgresql://localhost:5432/carddb";
        private static final String LOCAL_USER = "carduser";
        private static final String LOCAL_PASS = "cardpass";

        private static PostgreSQLContainer<?> postgres;

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            String url;
            String user;
            String pass;

            if (canConnect(LOCAL_URL, LOCAL_USER, LOCAL_PASS)) {
                url = LOCAL_URL;
                user = LOCAL_USER;
                pass = LOCAL_PASS;
                System.out.println("✅ Using local Postgres at " + url);
            } else {
                postgres = new PostgreSQLContainer<>("postgres:16")
                        .withDatabaseName("carddb")
                        .withUsername("carduser")
                        .withPassword("cardpass");
                postgres.start();

                url = postgres.getJdbcUrl();
                user = postgres.getUsername();
                pass = postgres.getPassword();
                System.out.println("🐳 Using Testcontainers Postgres at " + url);
            }

            applicationContext.getEnvironment().getSystemProperties().put("spring.datasource.url", url);
            applicationContext.getEnvironment().getSystemProperties().put("spring.datasource.username", user);
            applicationContext.getEnvironment().getSystemProperties().put("spring.datasource.password", pass);
        }

        private static boolean canConnect(String url, String user, String pass) {
            try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                return conn.isValid(2);
            } catch (SQLException e) {
                return false;
            }
        }
    }
}
