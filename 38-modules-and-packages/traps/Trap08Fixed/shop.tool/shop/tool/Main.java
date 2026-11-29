package shop.tool;

import java.lang.reflect.Field;
import shop.data.Info;

public class Main {
    public static void main(String[] args) throws ReflectiveOperationException {
        Field field = Info.class.getDeclaredField("secret");
        System.out.println("found the field " + field.getName());
        field.setAccessible(true);
        System.out.println(field.get(new Info()));
    }
}
