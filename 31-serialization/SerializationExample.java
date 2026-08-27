import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/** Serializes an in-memory object graph and demonstrates excluded state. */
public class SerializationExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) throws Exception {
		User.organization = "Before";
		User original = new User("Ada", "session-secret", new Address("London"));
		byte[] serialized;
		try (var bytes = new ByteArrayOutputStream();
				var out = new ObjectOutputStream(bytes)) {
			out.writeObject(original);
			serialized = bytes.toByteArray();
		}

		User.organization = "After";
		NonSerializableBase.constructorCalls = 0;
		try (var in = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
			User restored = (User) in.readObject();
			System.out.println("name=" + restored.name + " city=" + restored.address.city);
			System.out.println("token=" + restored.sessionToken
					+ " organization=" + User.organization);
			System.out.println("baseConstructorCalls="
					+ NonSerializableBase.constructorCalls);
		}

		try (var out = new ObjectOutputStream(new ByteArrayOutputStream())) {
			out.writeObject(new Message(new Connection()));
		} catch (NotSerializableException exception) {
			System.out.println("caught=" + exception.getClass().getSimpleName());
		}
	}

	/** Serializable root whose Address field is part of the reachable graph. */
	static class NonSerializableBase {
		static int constructorCalls;

		NonSerializableBase() {
			constructorCalls++;
		}
	}

	static final class User extends NonSerializableBase implements Serializable {
		private static final long serialVersionUID = 1L;
		static String organization;
		final String name;
		transient String sessionToken;
		final Address address;

		User(String name, String sessionToken, Address address) {
			this.name = name;
			this.sessionToken = sessionToken;
			this.address = address;
		}
	}

	static final class Address implements Serializable {
		private static final long serialVersionUID = 1L;
		final String city;

		Address(String city) {
			this.city = city;
		}
	}

	@SuppressWarnings("serial")
	static final class Message implements Serializable {
		private static final long serialVersionUID = 1L;
		final Connection connection;

		Message(Connection connection) {
			this.connection = connection;
		}
	}

	static final class Connection {}
}