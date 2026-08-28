package dev.education.jpamini;

import java.util.List;
import java.util.Optional;

public final class Repository<T> {
    private final Database database;
    private final Class<T> entityType;

    Repository(Database database, Class<T> entityType) {
        this.database = database;
        this.entityType = entityType;
    }

    public List<T> findAll() {
        return database.read(session -> session.findAll(entityType));
    }

    public Optional<T> findById(Object id) {
        return database.read(session -> session.findById(entityType, id));
    }

    public T insert(T entity) {
        return database.transaction(session -> session.insert(entity));
    }

    public T update(T entity) {
        return database.transaction(session -> session.update(entity));
    }

    public void delete(T entity) {
        database.transaction(session -> {
            session.delete(entity);
            return null;
        });
    }

    public List<T> findBy(String componentName, Object value) {
        return database.read(session -> session.findBy(entityType, componentName, value));
    }
}