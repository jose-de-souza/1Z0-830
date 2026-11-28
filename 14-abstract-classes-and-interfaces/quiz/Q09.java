// expect: does not compile
// message: abstract and final
// message: abstract and private
// message: abstract and static
// message: 3 errors
public class Q09 {
    abstract static class Task {
        abstract void a();

        abstract final void b();

        private abstract void c();

        abstract static void d();

        protected abstract void e();

        final void f() {
        }
    }

    public static void main(String[] args) {
        System.out.println("tasks");
    }
}
