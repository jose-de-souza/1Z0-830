// objective: Using Object-Oriented Concepts in Java
// key: C
// expect: output
// > -SL6 1 false
public class Q04 {
    enum Size {
        SMALL(1), LARGE(3) {
            @Override
            int boxes() {
                return super.boxes() * 2;
            }
        };

        private final int units;

        Size(int units) {
            this.units = units;
            System.out.print(name().charAt(0));
        }

        int boxes() {
            return units;
        }
    }

    public static void main(String[] args) {
        System.out.print("-");
        Size size = Size.valueOf("LARGE");
        System.out.println(size.boxes() + " " + size.ordinal() + " " + (size.getClass() == Size.class));
    }
}
