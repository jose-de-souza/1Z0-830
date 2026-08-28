package catalog.app;

import catalog.api.model.CatalogConstructor;
import catalog.api.model.CatalogEntity;
import catalog.api.model.Column;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Builds immutable objects from row data and runtime annotation metadata. */
public final class ReflectiveRowMapper<T> {
    private final Class<T> entityType;
    private final Constructor<T> constructor;
    private final List<ParameterBinding> bindings;

    public ReflectiveRowMapper(Class<T> entityType) {
        this.entityType = entityType;
        CatalogEntity entity = entityType.getAnnotation(CatalogEntity.class);
        if (entity == null) {
            throw new IllegalArgumentException("Missing @CatalogEntity: " + entityType.getName());
        }
        this.constructor = findConstructor(entityType);
        if (!constructor.trySetAccessible()) {
            throw new IllegalStateException("Package is not open to mapper: " + entity.value());
        }
        this.bindings = Arrays.stream(constructor.getParameters())
                .map(this::binding)
                .toList();
    }

    public T map(Map<String, Object> row) {
        Object[] arguments = bindings.stream()
                .map(binding -> binding.read(row))
                .toArray();
        try {
            return constructor.newInstance(arguments);
        } catch (InstantiationException | IllegalAccessException exception) {
            throw new IllegalStateException("Could not construct " + entityType.getName(), exception);
        } catch (InvocationTargetException exception) {
            throw propagate("Constructor rejected row", exception.getCause());
        }
    }

    public String describePlan() {
        return entityType.getSimpleName() + " private-constructor " + bindings;
    }

    @SuppressWarnings("unchecked")
    private Constructor<T> findConstructor(Class<T> type) {
        List<Constructor<?>> candidates = Arrays.stream(type.getDeclaredConstructors())
                .filter(candidate -> candidate.isAnnotationPresent(CatalogConstructor.class))
                .toList();
        if (candidates.size() != 1) {
            throw new IllegalArgumentException("Expected one @CatalogConstructor on "
                    + type.getName() + ", found " + candidates.size());
        }
        return (Constructor<T>) candidates.getFirst();
    }

    private ParameterBinding binding(Parameter parameter) {
        Column column = parameter.getAnnotation(Column.class);
        if (column == null) {
            throw new IllegalArgumentException("Missing @Column on " + parameter);
        }
        Type genericType = parameter.getParameterizedType();
        if (genericType instanceof ParameterizedType parameterized
                && parameterized.getRawType() == List.class) {
            Type[] arguments = parameterized.getActualTypeArguments();
            if (arguments.length != 1 || arguments[0] != String.class) {
                throw new IllegalArgumentException("Only List<String> is supported: " + parameter);
            }
        }
        return new ParameterBinding(column.value(), parameter.getType(), genericType);
    }

    private static RuntimeException propagate(String message, Throwable cause) {
        if (cause instanceof RuntimeException runtimeException) {
            return runtimeException;
        }
        if (cause instanceof Error error) {
            throw error;
        }
        return new IllegalStateException(message, cause);
    }

    private record ParameterBinding(String column, Class<?> rawType, Type genericType) {
        Object read(Map<String, Object> row) {
            if (!row.containsKey(column)) {
                throw new IllegalArgumentException("Missing column: " + column);
            }
            Object value = row.get(column);
            Class<?> expected = rawType.isPrimitive() ? wrapper(rawType) : rawType;
            if (value == null || !expected.isInstance(value)) {
                throw new IllegalArgumentException("Column " + column + " expected "
                        + expected.getSimpleName());
            }
            if (genericType instanceof ParameterizedType && value instanceof List<?> values
                    && values.stream().anyMatch(element -> !(element instanceof String))) {
                throw new IllegalArgumentException("Column " + column
                        + " contains a non-String element");
            }
            return value;
        }

        private static Class<?> wrapper(Class<?> primitive) {
            if (primitive == int.class) {
                return Integer.class;
            }
            throw new IllegalArgumentException("Unsupported primitive: " + primitive.getName());
        }

        @Override
        public String toString() {
            String type = genericType instanceof ParameterizedType
                    ? "List<String>"
                    : rawType.getSimpleName();
            return column + ":" + type;
        }
    }
}