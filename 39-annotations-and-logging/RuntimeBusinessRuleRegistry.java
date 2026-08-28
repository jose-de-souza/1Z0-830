import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Builds the same rule index at runtime through reflection. */
public final class RuntimeBusinessRuleRegistry {
    public List<String> discover(Class<?> componentType) {
        List<Method> methods = new ArrayList<>(List.of(componentType.getDeclaredMethods()));
        methods.sort(Comparator.comparing(Method::getName));

        List<String> entries = new ArrayList<>();
        for (Method method : methods) {
            for (BusinessRule rule : method.getAnnotationsByType(BusinessRule.class)) {
                entries.add(componentType.getSimpleName() + "#" + method.getName()
                        + ":" + rule.value() + ":" + rule.severity());
            }
        }
        return List.copyOf(entries);
    }
}