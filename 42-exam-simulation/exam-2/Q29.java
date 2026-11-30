// objective: Using Object-Oriented Concepts in Java
// key: B
// expect: output
// > false CCE CCE false
public class Q29 {
    interface Movable {
    }

    static class Animal {
    }

    static class Dog extends Animal implements Movable {
    }

    public static void main(String[] args) {
        Animal animal = new Animal();
        String text = (animal instanceof Movable) + " ";
        try {
            Dog dog = (Dog) animal;
            text += "dog ";
        } catch (ClassCastException e) {
            text += "CCE ";
        }
        try {
            Movable movable = (Movable) animal;
            text += "movable ";
        } catch (ClassCastException e) {
            text += "CCE ";
        }
        Dog none = (Dog) null;
        System.out.println(text + (none instanceof Dog));
    }
}
