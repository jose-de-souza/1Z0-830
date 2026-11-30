// objective: Using Object-Oriented Concepts in Java
// key: B
// expect: output
// > PCC
public class Q50 {
    static class Parent {
        String label = "P";

        String label() {
            return label;
        }
    }

    static class Child extends Parent {
        String label = "C";

        @Override
        String label() {
            return label;
        }
    }

    public static void main(String[] args) {
        Parent value = new Child();
        System.out.println(value.label + value.label() + ((Child) value).label);
    }
}
