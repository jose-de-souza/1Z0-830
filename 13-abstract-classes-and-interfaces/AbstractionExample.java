/**
 * Combines an abstract base contract with an independent payable capability.
 *
 * <p>The execution flow creates an {@link Invoice}, views it through the
 * {@link Payable} interface, calls {@code amount()}, and prints the number
 * returned by that method.</p>
 */
public class AbstractionExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	/** Starts the program and sends the invoice amount to standard output. */
	public static void main(String[] args) {
		// new creates an Invoice object; 15 is passed into its constructor parameter.
		// The variable has the narrower Payable type, so it exposes only amount().
		Payable payable = new Invoice(15);

		// Calling amount dispatches to Invoice.amount(), which returns the stored int.
		// println receives that int and writes its text form to the console.
		System.out.println(payable.amount());
	}

	/** A capability contract: every Payable value must be able to provide an amount. */
	interface Payable {
		/** Returns this value's amount as a whole number. */
		int amount();
	}

	/**
	 * An incomplete parent type that supplies a shared category without a concrete document.
	 * A subclass must provide a value for kind().
	 */
	abstract static class Document {
		/** Returns the document category chosen by a concrete subclass. */
		abstract String kind();
	}

	/** A concrete document that fulfills both the Document and Payable contracts. */
	static final class Invoice extends Document implements Payable {
		// This field belongs to each Invoice object and cannot be reassigned after construction.
		private final int amount;

		/** Receives construction data and stores it in this object's final field. */
		Invoice(int amount) {
			this.amount = amount;
		}

		/** Supplies the abstract method required by Document. */
		String kind() {
			return "invoice";
		}

		/** Supplies the interface method required by Payable. */
		public int amount() {
			return amount;
		}
	}
}