package com.mycompany.lab_10.dao.jdbc;

import com.mycompany.lab_10.dao.UnitOfWork;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Owns the MySQL connection settings and hands out connections. Inside a {@link #run(Supplier)}
 * block every statement on the calling thread shares one transaction.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class Database implements UnitOfWork {

    /** Location of the local, untracked settings file. */
    public static final Path CONFIG_FILE = Path.of("config", "db.properties");

    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    /**
     * @param url      JDBC url, for example jdbc:mysql://localhost:3306/carelink
     * @param user     database account
     * @param password account password
     */
    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Reads {@code config/db.properties} (keys {@code url}, {@code user}, {@code password}).
     *
     * @return the configured database
     * @throws DataAccessException if the file is missing or incomplete
     */
    public static Database fromConfigFile() {
        return fromConfigFile(CONFIG_FILE);
    }

    /**
     * @param file properties file to read
     * @return the configured database
     * @throws DataAccessException if the file is missing or incomplete
     */
    public static Database fromConfigFile(Path file) {
        if (!Files.isReadable(file)) {
            throw new DataAccessException("Database settings not found. Copy config/db.properties.example to "
                    + file + " and fill in your MySQL details.");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            throw new DataAccessException("Could not read " + file + ": " + e.getMessage());
        }
        String url = p.getProperty("url", "").trim();
        if (url.isEmpty()) {
            throw new DataAccessException("The 'url' setting in " + file + " is empty.");
        }
        return new Database(url, p.getProperty("user", "").trim(), p.getProperty("password", ""));
    }

    /**
     * @return a new connection to the configured server
     */
    public Connection open() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("Could not connect to MySQL", e);
        }
    }

    /**
     * @return true when the settings can open a connection
     */
    public boolean isReachable() {
        try (Connection c = open()) {
            return c.isValid(3);
        } catch (SQLException | DataAccessException e) {
            return false;
        }
    }

    /**
     * @return true when the calling thread is inside {@link #run(Supplier)}
     */
    public boolean inTransaction() {
        return current.get() != null;
    }

    @Override
    public <T> T run(Supplier<T> work) {
        if (inTransaction()) {
            return work.get();
        }
        try (Connection c = open()) {
            c.setAutoCommit(false);
            current.set(c);
            try {
                T result = work.get();
                c.commit();
                return result;
            } catch (RuntimeException | Error e) {
                rollback(c);
                throw e;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transaction failed", e);
        }
    }

    private static void rollback(Connection c) {
        try {
            c.rollback();
        } catch (SQLException ignored) {
            // the original failure is the one worth reporting
        }
    }

    /** Fills statement parameters. */
    @FunctionalInterface
    public interface Binder {
        /**
         * @param ps statement to fill
         * @throws SQLException on driver errors
         */
        void bind(PreparedStatement ps) throws SQLException;
    }

    /**
     * Converts one result row.
     *
     * @param <T> row type
     */
    @FunctionalInterface
    public interface RowMapper<T> {
        /**
         * @param rs positioned result set
         * @return the mapped row
         * @throws SQLException on driver errors
         */
        T map(ResultSet rs) throws SQLException;
    }

    /**
     * Runs a SELECT.
     *
     * @param <T>    row type
     * @param sql    statement text
     * @param binder parameter filler
     * @param mapper row converter
     * @return all rows in order
     */
    public <T> List<T> query(String sql, Binder binder, RowMapper<T> mapper) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                binder.bind(ps);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> rows = new ArrayList<>();
                    while (rs.next()) {
                        rows.add(mapper.map(rs));
                    }
                    return rows;
                }
            }
        });
    }

    /**
     * Runs a SELECT expected to return at most one row.
     *
     * @param <T>    row type
     * @param sql    statement text
     * @param binder parameter filler
     * @param mapper row converter
     * @return the first row, if any
     */
    public <T> Optional<T> queryOne(String sql, Binder binder, RowMapper<T> mapper) {
        return query(sql, binder, mapper).stream().findFirst();
    }

    /**
     * Runs an UPDATE or DELETE.
     *
     * @param sql    statement text
     * @param binder parameter filler
     * @return affected row count
     */
    public int update(String sql, Binder binder) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                binder.bind(ps);
                return ps.executeUpdate();
            }
        });
    }

    /**
     * Runs an INSERT and returns the generated key.
     *
     * @param sql    statement text
     * @param binder parameter filler
     * @return the new row's id
     */
    public long insert(String sql, Binder binder) {
        return withConnection(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                binder.bind(ps);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No key returned");
                    }
                    return keys.getLong(1);
                }
            }
        });
    }

    /** Work against a live connection. */
    @FunctionalInterface
    private interface ConnectionWork<T> {
        T apply(Connection c) throws SQLException;
    }

    private <T> T withConnection(ConnectionWork<T> work) {
        Connection shared = current.get();
        try {
            if (shared != null) {
                return work.apply(shared);
            }
            try (Connection c = open()) {
                return work.apply(c);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database error", e);
        }
    }
}
