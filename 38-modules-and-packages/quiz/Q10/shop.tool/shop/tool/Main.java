package shop.tool;

import java.lang.reflect.Field;

public class Main {
    static String read(String className) throws ReflectiveOperationException {
        Class<?> type = Class.forName(className);
        Field field = type.getDeclaredField("secret");
        field.setAccessible(true);
        return String.valueOf(field.get(type.getDeclaredConstructor().newInstance()));
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Module data = Class.forName("shop.data.pub.Info").getModule();
        System.out.println(read("shop.data.pub.Info") + ", " + read("shop.data.hidden.Keys") + ", "
                + data.getDescriptor().isOpen() + " " + data.isExported("shop.data.hidden"));
    }
}
