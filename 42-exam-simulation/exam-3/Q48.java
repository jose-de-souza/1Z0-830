// objective: Using Object-Oriented Concepts in Java
// key: E
// expect: does not compile
// message: attempting to assign weaker access privileges; was protected
// message: 1 error
public class Q48 {
    static class Base {
        protected void save() {
        }

        public Object load() {
            return "";
        }

        void log() {
        }

        static void reset() {
        }

        protected void archive() {
        }
    }

    static class Child extends Base {
        @Override
        public void save() {
        }

        @Override
        public String load() {
            return "";
        }

        @Override
        protected void log() {
        }

        static void reset() {
        }

        @Override
        void archive() {
        }
    }

    public static void main(String[] args) {
        new Child().save();
    }
}
