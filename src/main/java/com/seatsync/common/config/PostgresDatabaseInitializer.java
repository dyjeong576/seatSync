package com.seatsync.common.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

public class PostgresDatabaseInitializer implements EnvironmentPostProcessor, Ordered {

    private static final String POSTGRES_JDBC_PREFIX = "jdbc:postgresql:";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String datasourceUrl = environment.getProperty("spring.datasource.url");
        if (datasourceUrl == null || !datasourceUrl.startsWith(POSTGRES_JDBC_PREFIX)) {
            return;
        }

        PostgresUrl postgresUrl = PostgresUrl.parse(datasourceUrl);
        if ("postgres".equals(postgresUrl.database())) {
            return;
        }

        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password", "");

        try (Connection connection = DriverManager.getConnection(postgresUrl.maintenanceUrl(), username, password)) {
            if (!databaseExists(connection, postgresUrl.database())) {
                createDatabase(connection, postgresUrl.database());
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to initialize PostgreSQL database: " + postgresUrl.database(), exception);
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    private boolean databaseExists(Connection connection, String database) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("select 1 from pg_database where datname = ?")) {
            statement.setString(1, database);
            return statement.executeQuery().next();
        }
    }

    private void createDatabase(Connection connection, String database) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("create database " + quoteIdentifier(database));
        }
    }

    private String quoteIdentifier(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private record PostgresUrl(String database, String maintenanceUrl) {

        private static PostgresUrl parse(String datasourceUrl) {
            int queryStart = datasourceUrl.indexOf('?');
            String urlWithoutQuery = queryStart == -1 ? datasourceUrl : datasourceUrl.substring(0, queryStart);
            String query = queryStart == -1 ? "" : datasourceUrl.substring(queryStart);
            int databaseStart = urlWithoutQuery.lastIndexOf('/') + 1;

            if (databaseStart <= POSTGRES_JDBC_PREFIX.length() || databaseStart >= urlWithoutQuery.length()) {
                throw new IllegalArgumentException("PostgreSQL database name is required in spring.datasource.url");
            }

            String database = urlWithoutQuery.substring(databaseStart);
            String maintenanceUrl = urlWithoutQuery.substring(0, databaseStart) + "postgres" + query;

            return new PostgresUrl(database, maintenanceUrl);
        }
    }
}
