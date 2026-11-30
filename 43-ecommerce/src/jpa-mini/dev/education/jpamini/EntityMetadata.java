package dev.education.jpamini;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

final class EntityMetadata<T> {
    private record Property(RecordComponent outer, RecordComponent inner, String column, String sqlType) {
        Class<?> type() {
            return inner == null ? outer.getType() : inner.getType();
        }

        Object value(Object entity) {
            Object outerValue = invoke(outer, entity);
            return inner == null || outerValue == null ? outerValue : invoke(inner, outerValue);
        }
    }

    private final Class<T> type;
    private final String table;
    private final List<RecordComponent> components;
    private final List<Property> properties;
    private final RecordComponent id;
    private final RecordComponent version;
    private final Constructor<T> constructor;

    private static final ClassValue<EntityMetadata<?>> CACHE = new ClassValue<>() {
        @Override
        protected EntityMetadata<?> computeValue(Class<?> type) {
            return new EntityMetadata<>(type);
        }
    };

    /** The annotations of a class do not change, so they are read once for each entity class. */
    @SuppressWarnings("unchecked")
    static <T> EntityMetadata<T> of(Class<T> type) {
        return (EntityMetadata<T>) CACHE.get(type);
    }

    private EntityMetadata(Class<T> type) {
        if (!type.isAnnotationPresent(Entity.class) || !type.isRecord()) {
            throw new IllegalArgumentException(type.getName() + " must be an @Entity record");
        }
        Table tableAnnotation = type.getAnnotation(Table.class);
        table = tableAnnotation == null ? snakeCase(type.getSimpleName()) : tableAnnotation.name();
        this.type = type;
        components = List.of(type.getRecordComponents());
        List<RecordComponent> ids = components.stream().filter(c -> c.isAnnotationPresent(Id.class)).toList();
        if (ids.size() != 1) {
            throw new IllegalArgumentException(type.getName() + " must declare exactly one @Id");
        }
        id = ids.getFirst();
        List<RecordComponent> versions = components.stream().filter(c -> c.isAnnotationPresent(Version.class)).toList();
        if (versions.size() > 1) {
            throw new IllegalArgumentException(type.getName() + " cannot declare multiple @Version components");
        }
        version = versions.isEmpty() ? null : versions.getFirst();
        properties = components.stream().flatMap(component -> properties(component).stream()).toList();
        try {
            constructor = type.getDeclaredConstructor(components.stream()
                    .map(RecordComponent::getType).toArray(Class<?>[]::new));
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Cannot find canonical constructor for " + type.getName(), exception);
        }
    }

    String table() {
        return table;
    }

    String idColumn() {
        return property(id).column();
    }

    Object idValue(T entity) {
        return invoke(id, entity);
    }

    String columnForComponent(String componentName) {
        RecordComponent component = components.stream()
                .filter(candidate -> candidate.getName().equals(componentName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(type.getName() + " has no component " + componentName));
        return property(component).column();
    }

    String createTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + table + " ("
                + properties.stream().map(this::columnDefinition).collect(Collectors.joining(", ")) + ")";
    }

    String selectAllSql() {
        return selectPrefix() + " ORDER BY " + idColumn();
    }

    String selectByIdSql() {
        return selectPrefix() + " WHERE " + idColumn() + " = ?";
    }

    String selectByColumnSql(String componentName) {
        return selectPrefix() + " WHERE " + columnForComponent(componentName) + " = ? ORDER BY " + idColumn();
    }

    String insertSql() {
        List<Property> inserted = insertedProperties();
        String columns = inserted.stream().map(Property::column).collect(Collectors.joining(", "));
        String placeholders = inserted.stream().map(property -> "?").collect(Collectors.joining(", "));
        return "INSERT INTO " + table + " (" + columns + ") VALUES (" + placeholders + ")";
    }

    String updateSql() {
        String assignments = properties.stream()
                .filter(property -> property.outer() != id && property.outer() != version)
                .map(property -> property.column() + " = ?")
                .collect(Collectors.joining(", "));
        if (version != null) {
            assignments += ", " + property(version).column() + " = " + property(version).column() + " + 1";
        }
        return "UPDATE " + table + " SET " + assignments + " WHERE " + idColumn() + " = ?"
                + (version == null ? "" : " AND " + property(version).column() + " = ?");
    }

    String deleteSql() {
        return "DELETE FROM " + table + " WHERE " + idColumn() + " = ?";
    }

    T read(ResultSet rows, Session session) throws SQLException {
        Object[] arguments = new Object[components.size()];
        for (int index = 0; index < components.size(); index++) {
            RecordComponent component = components.get(index);
            OneToMany oneToMany = component.getAnnotation(OneToMany.class);
            if (oneToMany != null) {
                Object owner = rows.getObject(idColumn());
                arguments[index] = oneToMany.fetch() == FetchType.EAGER
                        ? session.findBy(oneToMany.targetEntity(), oneToMany.mappedBy(), owner)
                        : session.lazy(oneToMany.targetEntity(), oneToMany.mappedBy(), owner);
            } else if (component.isAnnotationPresent(Transient.class)) {
                arguments[index] = defaultValue(component.getType());
            } else if (component.isAnnotationPresent(Embedded.class)) {
                arguments[index] = readEmbedded(rows, component);
            } else {
                arguments[index] = readValue(rows, property(component));
            }
        }
        return construct(arguments);
    }

    void bindInsert(PreparedStatement statement, T entity) throws SQLException {
        bind(statement, entity, insertedProperties(), 1);
    }

    void bindUpdate(PreparedStatement statement, T entity) throws SQLException {
        List<Property> updated = properties.stream()
                .filter(property -> property.outer() != id && property.outer() != version)
                .toList();
        int parameter = bind(statement, entity, updated, 1);
        statement.setObject(parameter++, idValue(entity));
        if (version != null) {
            statement.setObject(parameter, invoke(version, entity));
        }
    }

    T afterInsert(T entity, Object generatedId) {
        Object[] arguments = componentValues(entity);
        arguments[components.indexOf(id)] = convertNumber(generatedId, id.getType());
        if (version != null && arguments[components.indexOf(version)] == null) {
            arguments[components.indexOf(version)] = convertNumber(0, version.getType());
        }
        return construct(arguments);
    }

    T afterUpdate(T entity) {
        if (version == null) return entity;
        Object[] arguments = componentValues(entity);
        int index = components.indexOf(version);
        arguments[index] = convertNumber(((Number) arguments[index]).longValue() + 1, version.getType());
        return construct(arguments);
    }

    private String selectPrefix() {
        return "SELECT " + properties.stream().map(Property::column).collect(Collectors.joining(", "))
                + " FROM " + table;
    }

    private List<Property> properties(RecordComponent component) {
        if (component.isAnnotationPresent(Transient.class)
                || component.isAnnotationPresent(OneToMany.class)) {
            return List.of();
        }
        Embedded embedded = component.getAnnotation(Embedded.class);
        if (embedded == null) return List.of(property(component));
        if (!component.getType().isAnnotationPresent(Embeddable.class) || !component.getType().isRecord()) {
            throw new IllegalArgumentException(component.getName() + " must have an @Embeddable record type");
        }
        return Arrays.stream(component.getType().getRecordComponents())
                .map(inner -> new Property(component, inner, embedded.prefix() + columnName(inner), sqlType(inner)))
                .toList();
    }

    private Property property(RecordComponent component) {
        JoinColumn join = component.getAnnotation(JoinColumn.class);
        return new Property(component, null, join == null ? columnName(component) : join.name(), sqlType(component));
    }

    private String columnDefinition(Property property) {
        RecordComponent component = property.inner() == null ? property.outer() : property.inner();
        Column column = component.getAnnotation(Column.class);
        JoinColumn join = property.outer().getAnnotation(JoinColumn.class);
        StringBuilder definition = new StringBuilder(property.column()).append(' ').append(property.sqlType());
        if (property.outer() == id) {
            if (id.isAnnotationPresent(GeneratedValue.class)) definition.append(" GENERATED BY DEFAULT AS IDENTITY");
            definition.append(" PRIMARY KEY");
        }
        boolean nullable = column != null && column.nullable() || join != null && join.nullable();
        if (!nullable) definition.append(" NOT NULL");
        if (column != null && column.unique()) definition.append(" UNIQUE");
        ManyToOne manyToOne = property.outer().getAnnotation(ManyToOne.class);
        OneToOne oneToOne = property.outer().getAnnotation(OneToOne.class);
        Class<?> target = manyToOne != null ? manyToOne.targetEntity() : oneToOne == null ? null : oneToOne.targetEntity();
        if (target != null) {
            if (oneToOne != null) {
                // A one-to-one partner belongs to one row only.
                definition.append(" UNIQUE");
            }
            EntityMetadata<?> targetMetadata = EntityMetadata.of(target);
            definition.append(" REFERENCES ").append(targetMetadata.table()).append('(')
                    .append(targetMetadata.idColumn()).append(')');
        }
        return definition.toString();
    }

    private List<Property> insertedProperties() {
        return properties.stream()
                .filter(property -> property.outer() != id || !id.isAnnotationPresent(GeneratedValue.class))
                .toList();
    }

    private int bind(PreparedStatement statement, T entity, List<Property> bound, int start) throws SQLException {
        int parameter = start;
        for (Property property : bound) {
            Object value = property.value(entity);
            if (property.outer() == version && value == null) {
                // A new entity may leave its version empty; the first version is 0.
                value = convertNumber(0, version.getType());
            }
            statement.setObject(parameter++, databaseValue(property, value));
        }
        return parameter;
    }

    private Object readEmbedded(ResultSet rows, RecordComponent outer) throws SQLException {
        RecordComponent[] innerComponents = outer.getType().getRecordComponents();
        Object[] values = new Object[innerComponents.length];
        List<Property> embeddedProperties = properties(outer);
        for (int index = 0; index < values.length; index++) values[index] = readValue(rows, embeddedProperties.get(index));
        try {
            Constructor<?> embeddedConstructor = outer.getType().getDeclaredConstructor(
                    Arrays.stream(innerComponents).map(RecordComponent::getType).toArray(Class<?>[]::new));
            return embeddedConstructor.newInstance(values);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Cannot construct embedded " + outer.getType().getName(), exception);
        }
    }

    private Object readValue(ResultSet rows, Property property) throws SQLException {
        Class<?> target = property.type();
        if (target.isEnum()) {
            Enumerated enumerated = property.outer().getAnnotation(Enumerated.class);
            if (enumerated != null && enumerated.value() == EnumType.ORDINAL) {
                Object value = rows.getObject(property.column());
                return value == null ? null : target.getEnumConstants()[((Number) value).intValue()];
            }
            String value = rows.getString(property.column());
            return value == null ? null : enumValue(target, value);
        }
        return rows.getObject(property.column(), target);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String value) {
        return Enum.valueOf((Class<? extends Enum>) type, value);
    }

    private Object databaseValue(Property property, Object value) {
        if (!(value instanceof Enum<?> enumeration)) return value;
        Enumerated enumerated = property.outer().getAnnotation(Enumerated.class);
        return enumerated != null && enumerated.value() == EnumType.ORDINAL ? enumeration.ordinal() : enumeration.name();
    }

    private Object[] componentValues(T entity) {
        return components.stream().map(component -> invoke(component, entity)).toArray();
    }

    private T construct(Object[] arguments) {
        try {
            return constructor.newInstance(arguments);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalArgumentException("Cannot construct " + type.getName(), exception);
        }
    }

    private static Object invoke(RecordComponent component, Object target) {
        try {
            return component.getAccessor().invoke(target);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalArgumentException("Cannot read " + component.getName(), exception);
        }
    }

    private static String columnName(RecordComponent component) {
        Column column = component.getAnnotation(Column.class);
        return column == null || column.name().isBlank() ? snakeCase(component.getName()) : column.name();
    }

    private static String sqlType(RecordComponent component) {
        Column column = component.getAnnotation(Column.class);
        if (column != null && !column.columnDefinition().isBlank()) return column.columnDefinition();
        Class<?> valueType = component.getType();
        Enumerated enumerated = component.getAnnotation(Enumerated.class);
        if (valueType.isEnum() && enumerated != null && enumerated.value() == EnumType.ORDINAL) return "INTEGER";
        if (valueType == String.class || valueType.isEnum()) return "VARCHAR(" + (column == null ? 255 : column.length()) + ")";
        if (valueType == Long.class || valueType == long.class) return "BIGINT";
        if (valueType == Integer.class || valueType == int.class) return "INTEGER";
        if (valueType == Boolean.class || valueType == boolean.class) return "BOOLEAN";
        if (valueType == BigDecimal.class) return "DECIMAL(12, 2)";
        if (valueType == Instant.class) return "TIMESTAMP WITH TIME ZONE";
        if (valueType == LocalDate.class) return "DATE";
        if (valueType == LocalDateTime.class) return "TIMESTAMP";
        throw new IllegalArgumentException("No SQL type mapping for " + component);
    }

    private static Object convertNumber(Object value, Class<?> targetType) {
        if (!(value instanceof Number number)) return value;
        if (targetType == Long.class || targetType == long.class) return number.longValue();
        if (targetType == Integer.class || targetType == int.class) return number.intValue();
        return value;
    }

    private static Object defaultValue(Class<?> targetType) {
        if (!targetType.isPrimitive()) return null;
        if (targetType == boolean.class) return false;
        if (targetType == char.class) return '\0';
        return 0;
    }

    private static String snakeCase(String value) {
        return value.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }
}
