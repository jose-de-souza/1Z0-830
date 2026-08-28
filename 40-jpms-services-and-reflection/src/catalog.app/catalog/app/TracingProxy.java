package catalog.app;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;

/** Creates interface proxies that record calls and preserve target failures. */
public final class TracingProxy {
    private TracingProxy() {
    }

    public static <T> T create(
            Class<T> contract, T target, List<String> calls) {
        Object proxy = Proxy.newProxyInstance(
                contract.getClassLoader(),
                new Class<?>[] {contract},
                (instance, method, arguments) -> invoke(target, method, arguments, calls));
        return contract.cast(proxy);
    }

    private static Object invoke(
            Object target, Method method, Object[] arguments, List<String> calls)
            throws Throwable {
        String values = arguments == null
                ? ""
                : String.join(",", Arrays.stream(arguments)
                        .map(String::valueOf)
                        .toList());
        calls.add(method.getName() + "(" + values + ")");
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }
}