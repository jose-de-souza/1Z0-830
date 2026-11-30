package dev.education.springmini;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;

/** Puts an object in front of a bean that runs its @Transactional methods in a transaction. */
final class TransactionalProxy {
    private TransactionalProxy() {
    }

    static boolean needsProxy(Class<?> type) {
        return type.isAnnotationPresent(Transactional.class)
                || Arrays.stream(type.getMethods()).anyMatch(method -> method.isAnnotationPresent(Transactional.class));
    }

    /**
     * Returns an object of a class that is made while the program runs. It implements the
     * interfaces of the target and nothing else, and hands every call to the lambda below.
     */
    static Object around(Object target, TransactionManager manager) {
        Class<?> type = target.getClass();
        Class<?>[] interfaces = type.getInterfaces();
        if (interfaces.length == 0) {
            throw new IllegalArgumentException("@Transactional bean must implement an interface: " + type.getName());
        }
        return Proxy.newProxyInstance(type.getClassLoader(), interfaces, (proxy, method, arguments) -> {
            // The annotation is on the method of the class, not on the method of the interface.
            Method implementation = type.getMethod(method.getName(), method.getParameterTypes());
            boolean transactional = type.isAnnotationPresent(Transactional.class)
                    || implementation.isAnnotationPresent(Transactional.class);
            if (!transactional) {
                return invoke(target, implementation, arguments);
            }
            return manager.execute(() -> invoke(target, implementation, arguments));
        });
    }

    /** Calls the real method, and lets its own exception out instead of the reflective wrapper. */
    private static Object invoke(Object target, Method method, Object[] arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot invoke " + method, exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Bean method failed: " + method, cause);
        }
    }
}
