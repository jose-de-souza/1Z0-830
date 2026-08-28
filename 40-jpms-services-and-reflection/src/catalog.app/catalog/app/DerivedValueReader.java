package catalog.app;

import catalog.api.model.DerivedValue;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Invokes private zero-argument methods selected by runtime metadata. */
public final class DerivedValueReader {
    public List<String> read(Object target) {
        return Arrays.stream(target.getClass().getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(DerivedValue.class))
                .sorted(Comparator.comparing(
                        method -> method.getAnnotation(DerivedValue.class).value()))
                .map(method -> invoke(target, method))
                .toList();
    }

    private String invoke(Object target, Method method) {
        if (method.getParameterCount() != 0 || method.getReturnType() != String.class) {
            throw new IllegalArgumentException("Invalid @DerivedValue method: " + method);
        }
        if (!method.trySetAccessible()) {
            throw new IllegalStateException("Package is not open for " + method);
        }
        try {
            return (String) method.invoke(target);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Could not access " + method, exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Derived method failed", cause);
        }
    }
}