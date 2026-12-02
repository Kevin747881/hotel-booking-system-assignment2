package com.cjlu.hotel.database;

import com.cjlu.hotel.exception.DatabaseException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Owns the embedded Derby connection for the desktop application. A
 * transaction connection is attached to the current thread so DAO calls made
 * by one service operation participate in the same database transaction.
 */
public final class DatabaseManager {

    private static final String DEFAULT_URL =
            System.getProperty("hotel.db.url", "jdbc:derby:data/hotel-booking-db;create=true");
    private static volatile DatabaseManager instance;

    private final String url;
    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    private DatabaseManager(String url) {
        this.url = url;
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            DriverManager.setLoginTimeout(10);
            if (url.startsWith("jdbc:derby:data/")) {
                Files.createDirectories(Path.of("data"));
            }
        } catch (Exception e) {
            throw new DatabaseException("Could not initialize the embedded Derby driver.", e);
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager(DEFAULT_URL);
                }
            }
        }
        return instance;
    }

    public static DatabaseManager createForUrl(String url) {
        return new DatabaseManager(url);
    }

    public String getUrl() {
        return url;
    }

    public Connection getConnection() throws SQLException {
        Connection open = transactionConnection.get();
        return open != null ? open : DriverManager.getConnection(url);
    }

    public <T> T withConnection(ConnectionWork<T> work) {
        Connection shared = transactionConnection.get();
        if (shared != null) {
            try {
                return work.execute(shared);
            } catch (SQLException e) {
                throw new DatabaseException("Database operation failed.", e);
            }
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            return work.execute(connection);
        } catch (SQLException e) {
            throw new DatabaseException("Database operation failed.", e);
        }
    }

    public <T> T inTransaction(TransactionWork<T> work) {
        if (transactionConnection.get() != null) {
            try {
                return work.execute();
            } catch (SQLException e) {
                throw new DatabaseException("Database operation failed.", e);
            }
        }

        Connection connection = null;
        try {
            connection = DriverManager.getConnection(url);
            connection.setAutoCommit(false);
            transactionConnection.set(connection);
            T result = work.execute();
            connection.commit();
            return result;
        } catch (SQLException e) {
            rollback(connection);
            throw new DatabaseException("Database transaction failed.", e);
        } catch (RuntimeException e) {
            rollback(connection);
            throw e;
        } finally {
            transactionConnection.remove();
            closeQuietly(connection);
        }
    }

    private static void rollback(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Preserve the original exception as the useful failure.
        }
    }

    private static void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
            // Connection close failures do not change the operation result.
        }
    }
}
