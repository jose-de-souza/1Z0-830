// expect: does not compile
// message: log() in Sub cannot override log() in Base
// message: lock() in Sub cannot override lock() in Base
// message: info() in Sub cannot override info() in Base
// message: 3 errors
public class Q03 {
    static class Base {
        public Number total() {
            return 1;
        }

        protected void log() {
        }

        void reset() {
        }

        final void lock() {
        }

        static void info() {
        }

        private void secret() {
        }
    }

    static class Sub extends Base {
        public Integer total() {
            return 2;
        }

        void log() {
        }

        public void reset() {
        }

        void lock() {
        }

        void info() {
        }

        void secret() {
        }
    }

    public static void main(String[] args) {
        System.out.println(new Sub().total());
    }
}
