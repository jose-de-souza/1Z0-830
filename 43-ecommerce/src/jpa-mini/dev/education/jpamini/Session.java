package dev.education.jpamini;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Session {
    private final Connection connection;
    private final Database database;

    Session(Connection connection, Database database) {
        this.connection = connection;
        this.database = database;
    }

    private PreparedStatement prepare(String sql) throws SQLException {
        database.sending(sql);
        return connection.prepareStatement(sql);
    }

    private PreparedStatement prepareInsert(String sql) throws SQLException {
        database.sending(sql);
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    /** The related rows of a lazy relationship: nothing is read until the list is used. */
    <T> List<T> lazy(Class<T> entityType, String componentName, Object value) {
        return new LazyList<>(() -> database.read(session -> session.findBy(entityType, componentName, value)));
    }

    public <T> List<T> findAll(Class<T> entityType) {
        EntityMetadata<T> metadata = EntityMetadata.of(entityType);
        try (PreparedStatement statement = prepare(metadata.selectAllSql());
                ResultSet rows = statement.executeQuery()) {
            List<T> entities = new ArrayList<>();
            while (rows.next()) {
                entities.add(metadata.read(rows, this));
            }
            return List.copyOf(entities);
        } catch (SQLException exception) {
            throw failure("find all", metadata, exception);
        }
    }

    public <T> Optional<T> findById(Class<T> entityType, Object id) {
        EntityMetadata<T> metadata = EntityMetadata.of(entityType);
        try (PreparedStatement statement = prepare(metadata.selectByIdSql())) {
            statement.setObject(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(metadata.read(rows, this)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw failure("find by id", metadata, exception);
        }
    }

    public <T> T insert(T entity) {
        EntityMetadata<T> metadata = metadataFor(entity);
        try (PreparedStatement statement = prepareInsert(metadata.insertSql())) {
            metadata.bindInsert(statement, entity);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new PersistenceException("Insert returned no generated key for " + metadata.table(), null);
                }
                return metadata.afterInsert(entity, keys.getObject(1));
            }
        } catch (SQLException exception) {
            throw failure("insert", metadata, exception);
        }
    }

    public <T> T update(T entity) {
        EntityMetadata<T> metadata = metadataFor(entity);
        try (PreparedStatement statement = prepare(metadata.updateSql())) {
            metadata.bindUpdate(statement, entity);
            if (statement.executeUpdate() != 1) {
                throw new PersistenceException("Optimistic update failed for " + metadata.table(), null);
            }
            return metadata.afterUpdate(entity);
        } catch (SQLException exception) {
            throw failure("update", metadata, exception);
        }
    }

    public <T> List<T> findBy(Class<T> entityType, String componentName, Object value) {
        EntityMetadata<T> metadata = EntityMetadata.of(entityType);
        try (PreparedStatement statement = prepare(metadata.selectByColumnSql(componentName))) {
            statement.setObject(1, value);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> entities = new ArrayList<>();
                while (rows.next()) {
                    entities.add(metadata.read(rows, this));
                }
                return List.copyOf(entities);
            }
        } catch (SQLException exception) {
            throw failure("find by " + componentName, metadata, exception);
        }
    }

    public <T> void delete(T entity) {
        EntityMetadata<T> metadata = metadataFor(entity);
        try (PreparedStatement statement = prepare(metadata.deleteSql())) {
            statement.setObject(1, metadata.idValue(entity));
            if (statement.executeUpdate() != 1) {
                throw new IllegalArgumentException("No " + metadata.table() + " row matches the entity id");
            }
        } catch (SQLException exception) {
            throw failure("delete", metadata, exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> EntityMetadata<T> metadataFor(T entity) {
        return EntityMetadata.of((Class<T>) entity.getClass());
    }

    private static PersistenceException failure(
            String operation, EntityMetadata<?> metadata, SQLException exception) {
        return new PersistenceException("Cannot " + operation + " in " + metadata.table(), exception);
    }
}