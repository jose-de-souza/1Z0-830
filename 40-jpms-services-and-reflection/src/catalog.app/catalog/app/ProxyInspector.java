package catalog.app;

import java.lang.reflect.Proxy;

/** Reports whether an object is a JDK dynamic proxy. */
public final class ProxyInspector {
    private ProxyInspector() {
    }

    public static String kind(Object value) {
        return Proxy.isProxyClass(value.getClass()) ? "dynamic" : "concrete";
    }
}