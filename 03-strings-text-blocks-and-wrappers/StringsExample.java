/** Demonstrates immutable String operations, text-block whitespace, and parsing. */
public class StringsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) {
		String source = "Java,streams,records";
		System.out.println("charAt(0)=" + source.charAt(0));
		System.out.println("indexOf(streams)=" + source.indexOf("streams"));
		System.out.println("substring(5,12)=" + source.substring(5, 12));
		System.out.println("prefix/suffix/contains="
				+ source.startsWith("Java") + "/"
				+ source.endsWith("records") + "/"
				+ source.contains("streams"));
		System.out.println("replace=" + source.replace(",", " | "));
		System.out.println("repeat=" + "ha".repeat(3));

		String[] topics = source.split(",");
		System.out.println("split/join=" + topics.length + "/" + String.join(" + ", topics));

		String block = """
				alpha
				  beta
				""";
		System.out.println("block=" + visible(block));
		System.out.println("strip=" + visible(block.strip()));
		System.out.println("indent(2)=" + visible(block.indent(2)));
		String escapedBlock = """
				alpha\s
				beta\
				gamma
				""";
		System.out.println("text-block escapes=" + visible(escapedBlock));

		Integer number = Integer.valueOf("21");
		System.out.println("wrapper=" + number);
	}

	private static String visible(String value) {
		return value.replace(" ", "_").replace("\n", "\\n");
	}
}