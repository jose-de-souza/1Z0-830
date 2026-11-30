package dev.education.springmini;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The container: creates one object of every managed class, in the order their constructors
 * need them, and keeps it. Asking for a type gives the one bean that is assignable to it.
 */
final class BeanFactory {
    private final List<Class<?>> definitions;
    private final Map<Class<?>, Object> instances = new HashMap<>();
    /** The @Bean methods of the @Configuration classes, by the type they return. */
    private final Map<Class<?>, Method> factories = new HashMap<>();
    /** The classes being created right now, outermost first; finds a circle of dependencies. */
    private final ArrayDeque<Class<?>> constructing = new ArrayDeque<>();

    BeanFactory(List<Class<?>> definitions) {
        this.definitions = List.copyOf(definitions);
        for (Class<?> definition : definitions) {
            if (definition.isAnnotationPresent(Configuration.class)) {
                for (Method method : definition.getDeclaredMethods()) {
                    if (method.isAnnotationPresent(Bean.class)) {
                        factories.put(method.getReturnType(), method);
                    }
                }
            }
        }
        definitions.forEach(this::getDefinition);
        List.copyOf(factories.keySet()).forEach(this::getDependency);
    }

    /** The one bean that can be used where the given type is asked for. */
    <T> T get(Class<T> requiredType) {
        return requiredType.cast(getDependency(requiredType));
    }

    List<Object> controllers() {
        return instances.values().stream().distinct()
                .filter(bean -> bean.getClass().isAnnotationPresent(RestController.class)
                        || bean.getClass().isAnnotationPresent(Controller.class))
                .toList();
    }

    List<Object> advice() {
        return instances.values().stream().distinct()
                .filter(bean -> bean.getClass().isAnnotationPresent(ControllerAdvice.class))
                .toList();
    }

    /** Creates the bean of a listed class, after the beans its constructor asks for. */
    private Object getDefinition(Class<?> type) {
        Object existing = instances.get(type);
        if (existing != null) {
            return existing;
        }
        if (!managed(type)) {
            throw new IllegalArgumentException(type.getName() + " is not a managed type");
        }
        if (constructing.contains(type)) {
            throw new IllegalArgumentException("Circular dependency: " + constructing + " -> " + type.getName());
        }
        constructing.addLast(type);
        try {
            Constructor<?> constructor = injectableConstructor(type);
            Object[] arguments = Arrays.stream(constructor.getParameterTypes()).map(this::getDependency).toArray();
            Object target = constructor.newInstance(arguments);
            // What the other beans receive is the proxy, if the class needs one.
            Object exposed = TransactionalProxy.needsProxy(type)
                    ? TransactionalProxy.around(target, (TransactionManager) getDependency(TransactionManager.class))
                    : target;
            instances.put(type, exposed);
            return exposed;
        } catch (InvocationTargetException exception) {
            throw new IllegalArgumentException("Cannot create bean " + type.getName(), exception.getCause());
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Cannot create bean " + type.getName(), exception);
        } finally {
            constructing.removeLast();
        }
    }

    /**
     * Finds the bean for a constructor parameter: one that exists, or the one listed class that
     * fits, or the one @Bean method that returns a fitting type. Two candidates are an error.
     */
    private Object getDependency(Class<?> requiredType) {
        List<Object> existing = instances.values().stream().distinct().filter(requiredType::isInstance).toList();
        if (existing.size() == 1) {
            return existing.getFirst();
        }
        List<Class<?>> candidates = definitions.stream().filter(requiredType::isAssignableFrom).toList();
        if (candidates.size() == 1) {
            return getDefinition(candidates.getFirst());
        }
        List<Class<?>> factoryTypes = factories.keySet().stream().filter(requiredType::isAssignableFrom).toList();
        if (factoryTypes.size() == 1) {
            return getFactoryBean(factoryTypes.getFirst());
        }
        int found = existing.size() + candidates.size() + factoryTypes.size();
        throw new IllegalArgumentException("Expected one bean for " + requiredType.getName()
                + ", found " + (found == 0 ? "none" : "several"));
    }

    private Object getFactoryBean(Class<?> type) {
        Object existing = instances.get(type);
        if (existing != null) {
            return existing;
        }
        Method method = factories.get(type);
        Object configuration = getDefinition(method.getDeclaringClass());
        Object[] arguments = Arrays.stream(method.getParameterTypes()).map(this::getDependency).toArray();
        try {
            Object bean = method.invoke(configuration, arguments);
            instances.put(type, bean);
            return bean;
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalArgumentException("Cannot invoke @Bean method " + method, exception);
        }
    }

    private static Constructor<?> injectableConstructor(Class<?> type) {
        List<Constructor<?>> autowired = Arrays.stream(type.getConstructors())
                .filter(constructor -> constructor.isAnnotationPresent(Autowired.class)).toList();
        if (autowired.size() == 1) {
            return autowired.getFirst();
        }
        Constructor<?>[] constructors = type.getConstructors();
        if (constructors.length == 1) {
            return constructors[0];
        }
        throw new IllegalArgumentException(type.getName() + " needs one public constructor or one @Autowired constructor");
    }

    private static boolean managed(Class<?> type) {
        return type.isAnnotationPresent(Component.class) || type.isAnnotationPresent(Service.class)
                || type.isAnnotationPresent(Repository.class) || type.isAnnotationPresent(Controller.class)
                || type.isAnnotationPresent(RestController.class) || type.isAnnotationPresent(Configuration.class)
                || type.isAnnotationPresent(ControllerAdvice.class)
                || type.isAnnotationPresent(SpringBootApplication.class);
    }
}
