// expect: output
// > open database
// > open file
// > database < lock O-1
// > file < O-1
// > close file
// > close database
// > export of O-1 ended
// > ok
// > open database
// > open file
// > database < lock O-2
// > close file
// > close database
// > export of O-2 ended
// > failed: cannot export O-2
// > open database
// > open file
// > database < lock O-3
// > file < O-3
// > close file
// > close database
// > export of O-3 ended
// > failed: file did not close
// >   also: database did not close
// > open database
// > open file
// > database < lock O-4
// > close file
// > close database
// > export of O-4 ended
// > failed: cannot export O-4
// >   also: file did not close
// >   also: database did not close
public class ExportJob {
    static class ExportFailedException extends Exception {
        private static final long serialVersionUID = 1L;

        ExportFailedException(String message) {
            super(message);
        }
    }

    static class Connection implements AutoCloseable {
        private final String name;
        private final boolean failsOnClose;

        Connection(String name, boolean failsOnClose) {
            this.name = name;
            this.failsOnClose = failsOnClose;
            System.out.println("open " + name);
        }

        void write(String line) {
            System.out.println(name + " < " + line);
        }

        @Override
        public void close() throws ExportFailedException {
            System.out.println("close " + name);
            if (failsOnClose) {
                throw new ExportFailedException(name + " did not close");
            }
        }
    }

    static void export(String orderId, boolean bodyFails, boolean closeFails) throws ExportFailedException {
        try (Connection database = new Connection("database", closeFails);
                Connection file = new Connection("file", closeFails)) {
            database.write("lock " + orderId);
            if (bodyFails) {
                throw new ExportFailedException("cannot export " + orderId);
            }
            file.write(orderId);
        } finally {
            System.out.println("export of " + orderId + " ended");
        }
    }

    static void run(String orderId, boolean bodyFails, boolean closeFails) {
        try {
            export(orderId, bodyFails, closeFails);
            System.out.println("ok");
        } catch (ExportFailedException problem) {
            System.out.println("failed: " + problem.getMessage());
            for (Throwable suppressed : problem.getSuppressed()) {
                System.out.println("  also: " + suppressed.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        run("O-1", false, false);
        run("O-2", true, false);
        run("O-3", false, true);
        run("O-4", true, true);
    }
}
