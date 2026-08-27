import java.io.IOException;

/** Shows a primary body failure, suppressed close failures, and reverse closure. */
public class ResourcesExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) {
		try (FailingResource first = new FailingResource("first");
				FailingResource second = new FailingResource("second")) {
			first.use();
			second.use();
			System.out.println("body throws");
			throw new IOException("body failure");
		} catch (IOException primary) {
			System.out.println("caught primary: " + primary.getMessage());
			for (Throwable suppressed : primary.getSuppressed()) {
				System.out.println("suppressed: " + suppressed.getMessage());
			}
		}
	}

	static final class FailingResource implements AutoCloseable {
		private final String name;

		FailingResource(String name) {
			this.name = name;
		}

		void use() {
		}

		@Override
		public void close() throws IOException {
			System.out.println("close " + name);
			throw new IOException("close failure: " + name);
		}
	}
}