import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/** Discovers and invokes one checkout operation from runtime annotations. */
public final class RuntimeCheckoutFramework {
    public CheckoutResult run(Object component, CheckoutRequest request) {
        Class<?> componentType = component.getClass();
        StoreComponent marker = componentType.getAnnotation(StoreComponent.class);
        if (marker == null || !marker.value().equals("checkout")) {
            throw new IllegalArgumentException("Not a checkout component: "
                    + componentType.getName());
        }

        List<Method> operations = Arrays.stream(componentType.getMethods())
                .filter(method -> method.getAnnotationsByType(BusinessRule.class).length > 0)
                .filter(method -> Arrays.equals(
                        method.getParameterTypes(), new Class<?>[] {CheckoutRequest.class}))
                .filter(method -> method.getReturnType() == CheckoutResult.class)
                .toList();
        if (operations.size() != 1) {
            throw new IllegalStateException("Expected one checkout operation, found "
                    + operations.size());
        }

        return invoke(operations.getFirst(), component, request);
    }

    private CheckoutResult invoke(Method method, Object component, CheckoutRequest request) {
        try {
            return (CheckoutResult) method.invoke(component, request);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Checkout operation is not accessible", exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Checkout operation failed", cause);
        }
    }
}