package dev.education.jpamini;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;

public final class Database {
    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Session> currentSession = new ThreadLocal<>();

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public void createTables(Class<?>... entityTypes) {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (Class<?> entityType : entityTypes) {
                statement.executeUpdate(new EntityMetadata<>(entityType).createTableSql());
            }
        } catch (SQLException exception) {
            throw new PersistenceException("Cannot create tables for " + Arrays.toString(entityTypes), exception);
        }
    }

    /** The statements that the annotations of an entity record turn into, for reading and for tests. */
    public static List<String> sqlFor(Class<?> entityType) {
        EntityMetadata<?> metadata = new EntityMetadata<>(entityType);
        return List.of(metadata.createTableSql(), metadata.insertSql(), metadata.updateSql(),
                metadata.selectByIdSql());
    }

    public <T> Repository<T> repository(Class<T> entityType) {
        return new Repository<>(this, entityType);
    }

    public <R> R transaction(TransactionWork<R> work) {
        Session existing = currentSession.get();
        if (existing != null) {
            return work.execute(existing);
        }
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            Session session = new Session(connection);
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

    <R> R read(TransactionWork<R> work) {
        Session existing = currentSession.get();
        if (existing != null) {
            return work.execute(existing);
        }
        try (Connection connection = open()) {
            return work.execute(new Session(connection));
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