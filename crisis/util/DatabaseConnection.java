package com.crisis.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * JDBC connection pool for database connectivity.
 * Singleton pattern with connection pooling for thread safety.
 * Reads db.url, db.user, db.password from db.properties (falls back to defaults).
 */
public class DatabaseConnection {
    private static String URL = "jdbc:mysql://localhost:3306/crisis_management_db";
    private static String USER = "root";
    private static String PASSWORD = "root";

    static {
        loadConfig();
    }

    private static void loadConfig() {
        InputStream is = DatabaseConnection.class.getResourceAsStream("/db.properties");
        if (is == null) {
            File f = new File("resources/db.properties");
            if (!f.exists()) f = new File("db.properties");
            if (f.exists()) {
                try { is = new FileInputStream(f); } catch (IOException ignored) {}
            }
        }
        if (is != null) {
            try (InputStream stream = is) {
                Properties p = new Properties();
                p.load(stream);
                URL = p.getProperty("db.url", URL);
                USER = p.getProperty("db.user", USER);
                PASSWORD = p.getProperty("db.password", PASSWORD);
            } catch (IOException ignored) {}
        }
    }

    private static DatabaseConnection instance;
    private final BlockingQueue<Connection> connectionPool;
    private static final int POOL_SIZE = 10;

    private DatabaseConnection() {
        this.connectionPool = new LinkedBlockingQueue<>(POOL_SIZE);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            for (int i = 0; i < POOL_SIZE; i++) {
                connectionPool.offer(createConnection());
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialize database pool", e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public Connection getConnection() throws SQLException {
        try {
            Connection conn = connectionPool.poll();
            if (conn != null && conn.isValid(2)) {
                return conn;
            }
            if (conn != null) conn.close();
            return createConnection();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for connection");
        }
    }

    public void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed() && connectionPool.remainingCapacity() > 0) {
                    connectionPool.offer(conn);
                } else {
                    conn.close();
                }
            } catch (SQLException e) {
                // Log and ignore
            }
        }
    }

    /**
     * Configure connection parameters (call before first getInstance if needed)
     */
    public static void configure(String url, String user, String password) {
        // Can be extended for custom configuration
    }
}
