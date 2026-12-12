package app.core.database.postgres;

import app.core.helpers.trace.exception.LogLevel;
import app.core.helpers.utils.Info;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.DatabaseException;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static app.core.helpers.utils.Info.*;

@LogLevel(logError = true)
@ConfigProperties(prefix = "quarkus.datasource.jdbc")
public class DatabaseConfig {

    @ConfigProperty(name = "url")
    private final String jdbcUrl;

    @ConfigProperty(name = "username")
    private final String username;

    @ConfigProperty(name = "password")
    private final String password;

    private final String defaultSchemaName;

    public DatabaseConfig() {
        this.jdbcUrl = databaseBaseURL();
        this.username = databaseUser();
        this.password = databasePassword();
        this.defaultSchemaName = Info.defaultSchemaName();
    }

    public static void executeUpdate(String sql) throws SQLException {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        Connection connection = DriverManager.getConnection(databaseConfig.getJdbcUrl(), databaseConfig.getUsername(), databaseConfig.getPassword());

        Statement statement = connection.createStatement();

        statement.executeUpdate(sql);
    }

    public static ResultSet executeQuery(String sql) throws SQLException {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        Connection connection = DriverManager.getConnection(databaseConfig.getJdbcUrl(), databaseConfig.getUsername(), databaseConfig.getPassword());

        Statement statement = connection.createStatement();

        return statement.executeQuery(sql);
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getDefaultSchemaName() {
        return defaultSchemaName;
    }

    public Database getDatabase() throws SQLException, DatabaseException {

        DatabaseConfig databaseConfig = new DatabaseConfig();

        Connection connection = DriverManager.getConnection(databaseConfig.getJdbcUrl(), databaseConfig.getUsername(), databaseConfig.getPassword());

        Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));

        database.setDefaultSchemaName(databaseConfig.getDefaultSchemaName());

        return database;
    }
}