// expect: output
// > NEW
public class Trap07Fixed {
    enum Status { NEW, PAID }

    public static void main(String[] args) {
        Status status = Status.NEW;
        System.out.println(status);
    }
}
