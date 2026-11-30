package dev.education.jpamini;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public final class Database {
    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Session> currentSession = new ThreadLocal<>();
    private volatile Consumer<String> sqlListener = sql -> { };

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Hands every SQL text to the listener just before it is sent, for a log or a test. */
    public void onSql(Consumer<String> listener) {
        sqlListener = listener;
    }

    void sending(String sql) {
        sqlListener.accept(sql);
    }

    /** Creates the tables that do not exist yet. A table must come after the tables it refers to. */
    public void createTables(Class<?>... entityTypes) {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (Class<?> entityType : entityTypes) {
                String sql = EntityMetadata.of(entityType).createTableSql();
                sending(sql);
                statement.executeUpdate(sql);
            }
        } catch (SQLException exception) {
            throw new PersistenceException("Cannot create tables for " + Arrays.toString(entityTypes), exception);
        }
    }

    /** The statements that the annotations of an entity record turn into, for reading and for tests. */
    public static List<String> sqlFor(Class<?> entityType) {
        EntityMetadata<?> metadata = EntityMetadata.of(entityType);
        return List.of(metadata.createTableSql(), metadata.insertSql(), metadata.updateSql(),
                metadata.selectByIdSql());
    }

    public <T> Repository<T> repository(Class<T> entityType) {
        return new Repository<>(this, entityType);
    }

    /**
     * Runs the work in one transaction. If this thread is in a transaction already, the work
     * joins it, and only the outermost call commits or rolls back.
     */
    public <R> R transaction(TransactionWork<R> work) {
        Session existing = currentSession.get();
        if (existing != null) {
            return work.execute(existing);
        }
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            Session session = new Session(connection, this);
            currentSession.set(session);
            try {
                R result = work.execute(session);
                connection.commit();
                return result;
            } catch (RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            } finally {
                currentSession.remove();
            }
        } catch (SQLException exception) {
            throw new PersistenceException("Database transaction failed", exception);
        }
    }

    /** A read joins the transaction of this thread if there is one; otherwise it gets a connection for itself. */
    <R> R read(TransactionWork<R> work) {
        Session existing = currentSession.get();
        if (existing != null) {
            return work.execute(existing);
        }
        try (Connection connection = open()) {
            return work.execute(new Session(connection, this));
        } catch (SQLException exception) {
            throw new PersistenceException("Database read failed", exception);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static void rollback(Connection connection, RuntimeException original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            original.addSuppressed(rollbackFailure);
        }
    }
}