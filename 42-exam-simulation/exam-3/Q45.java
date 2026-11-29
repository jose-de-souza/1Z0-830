// objective: Using Object-Oriented Concepts in Java
// key: E
// expect: output
// > 214325 none Java
public class Q45 {
    static class Product {
        final String name;

        Product() {
            this("none");
            System.out.print("1");
        }

        Product(String name) {
            this.name = name;
            System.out.print("2");
        }
    }

    static class Book extends Product {
        Book() {
            this(0);
            System.out.print("3");
        }

        Book(int pages) {
            System.out.print("4");
        }

        Book(String title) {
            super(title);
            System.out.print("5");
        }
    }

    public static void main(String[] args) {
        Book first = new Book();
        Book second = new Book("Java");
        System.out.println(" " + first.name + " " + second.name);
    }
}
