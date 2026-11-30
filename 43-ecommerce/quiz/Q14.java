// expect: output
// > quantity 3 Line[sku=KB-21, quantity=3]
import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;

public class Q14 {
    record Line(String sku, int quantity) {
        Line {
            if (quantity < 1) {
                throw new IllegalArgumentException("quantity");
            }
        }

        Line(String sku) {
            this(sku, 1);
        }
    }

    public static void main(String[] args) throws Exception {
        RecordComponent[] components = Line.class.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        for (int index = 0; index < components.length; index++) {
            types[index] = components[index].getType();
        }
        Constructor<Line> constructor = Line.class.getDeclaredConstructor(types);
        Line line = constructor.newInstance("KB-21", 3);
        System.out.println(components[1].getName() + " " + components[1].getAccessor().invoke(line) + " " + line);
    }
}
