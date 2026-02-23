package com.gestionclient.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Thread-safe Singleton that manages the JDBC connection to the database.
 *
 * <p>Design rationale:
 * <ul>
 *   <li>Singleton ensures a single shared connection for the desktop app lifetime.</li>
 *   <li>Lazy initialisation with double-checked locking keeps startup fast.</li>
 *   <li>Credentials are read from {@code db.properties} on the classpath —
 *       never hard-coded in source.</li>
 * </ul>
 *
 * <p>Usage:
 * <pre>{@code
 *   Connection conn = DatabaseConnection.getInstance().getConnection();
 * }</pre>
 */
public final class DatabaseConnection {

    // ── Constants ────────────────────────────────────────────────────────────

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String PROP_URL      = "db.url";
    private static final String PROP_USERNAME = "db.username";
    private static final String PROP_PASSWORD = "db.password";

    // ── Singleton state ──────────────────────────────────────────────────────

    /** Volatile ensures visibility across threads without full synchronisation. */
    private static volatile DatabaseConnection instance;

    private Connection connection;
    private final Properties properties;

    // ── Constructor ──────────────────────────────────────────────────────────

    private DatabaseConnection() {
        properties = loadProperties();
        AppLogger.info("DatabaseConnection: properties loaded from " + PROPERTIES_FILE);
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Returns the singleton instance (creates it on first call).
     *
     * @return {@code DatabaseConnection} singleton
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Returns an open {@link Connection}, creating or re-opening it if necessary.
     *
     * @return valid {@code Connection}
     * @throws AppException if the connection cannot be established
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = openConnection();
                AppLogger.info("DatabaseConnection: new connection established.");
            }
        } catch (SQLException e) {
            throw new AppException("Cannot verify or reopen DB connection: " + e.getMessage(), e);
        }
        return connection;
    }

    /**
     * Closes the current connection and resets the singleton state.
     * Call this only on application shutdown.
     */
    public void close() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    AppLogger.info("DatabaseConnection: connection closed.");
                }
            } catch (SQLException e) {
                AppLogger.warning("DatabaseConnection: error while closing — " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private Connection openConnection() {
        final String url      = properties.getProperty(PROP_URL);
        final String username = properties.getProperty(PROP_USERNAME);
        final String password = properties.getProperty(PROP_PASSWORD);

        if (url == null || url.isBlank()) {
            throw new AppException("db.url is missing or blank in " + PROPERTIES_FILE);
        }

        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new AppException(
                "Failed to connect to database at [" + url + "]: " + e.getMessage(), e
            );
        }
    }

    private Properties loadProperties() {
        final Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (is == null) {
                throw new AppException(PROPERTIES_FILE + " not found on classpath.");
            }
            props.load(is);
        } catch (IOException e) {
            throw new AppException("Failed to load " + PROPERTIES_FILE + ": " + e.getMessage(), e);
        }
        return props;
    }
}
