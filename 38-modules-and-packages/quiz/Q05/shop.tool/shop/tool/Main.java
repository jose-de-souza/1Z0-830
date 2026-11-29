package shop.tool;

import java.lang.reflect.Field;

public class Main {
    static String read(String className, String fieldName) {
        try {
            Class<?> type = Class.forName(className);
            Field field = type.getDeclaredField(fieldName);
            field.setAccessible(true);
            return String.valueOf(field.get(type.getDeclaredConstructor().newInstance()));
        } catch (ReflectiveOperationException | RuntimeException problem) {
            return problem.getClass().getSimpleName();
        }
    }

    public static void main(String[] args) {
        System.out.println(read("shop.data.pub.Info", "name") + " " + read("shop.data.pub.Info", "secret") + " "
                + read("shop.data.conf.Settings", "secret"));
    }
}
