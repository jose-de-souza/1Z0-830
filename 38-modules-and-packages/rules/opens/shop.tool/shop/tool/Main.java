package shop.tool;

import java.lang.reflect.Field;

/** Tries to read one field in each of three packages through reflection. */
public class Main {
    static String read(String className, String fieldName) {
        try {
            Class<?> type = Class.forName(className);
            Object object = type.getDeclaredConstructor().newInstance();
            Field field = type.getDeclaredField(fieldName);
            field.setAccessible(true);
            return String.valueOf(field.get(object));
        } catch (ReflectiveOperationException | RuntimeException problem) {
            return problem.getClass().getSimpleName();
        }
    }

    public static void main(String[] args) {
        System.out.println("exported, public field:  " + read("shop.data.exported.Info", "name"));
        System.out.println("exported, private field: " + read("shop.data.exported.Info", "secret"));
        System.out.println("opened, private field:   " + read("shop.data.opened.Settings", "secret"));
        System.out.println("closed, public field:    " + read("shop.data.closed.Keys", "name"));
        Module data = new shop.data.exported.Info().getClass().getModule();
        System.out.println(data.isExported("shop.data.opened") + " " + data.isOpen("shop.data.opened") + " "
                + data.isOpen("shop.data.exported") + " " + data.isOpen("shop.data.opened", Main.class.getModule()));
    }
}
