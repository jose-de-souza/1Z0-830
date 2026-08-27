# Byte and Character I/O

## Goal

I/O distinguishes raw byte transport from character decoding and encoding.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac CharacterIoExample.java
java CharacterIoExample
```

## Mechanics and Example

`InputStream` and `OutputStream` handle bytes; `Reader` and `Writer` handle characters according to a charset. `BufferedReader` adds efficient buffering and convenient line reading. The example wraps an in-memory String in `StringReader`, reads two lines, and closes the wrapper through try-with-resources.

`read()` returns one byte or character as an `int`, or `-1` at end of input. Bulk `read(byte[])` returns the count actually read, which may be smaller than the array. Never assume one call fills a buffer. `InputStreamReader` decodes bytes through a charset; `OutputStreamWriter` encodes characters. Specify the charset at external boundaries when the default is not an intentional contract.

`System.in`, `System.out`, and `System.err` are the standard byte input and print streams. `Console` can read lines and passwords when a console is attached, but `System.console()` may return `null` in an IDE or redirected process. Check for `null` before calling it; the example reports availability without blocking for input.

`Scanner` tokenizes input and can parse primitives. A token method such as `nextInt()` leaves the line separator pending, so the immediately following `nextLine()` returns the remainder of that same line, which may be empty. The example uses a fixed String source to make this behavior deterministic. `PrintWriter` and `PrintStream` provide formatted text output, but their error-reporting behavior differs from ordinary writers.

`InputStreamReader` bridges bytes to decoded characters, while `OutputStreamWriter` bridges characters to encoded bytes. Buffer the bridge when many small operations are expected, and close or flush a writer before inspecting its destination so buffered characters are emitted.

`markSupported()` reports whether bookmarking is available. After `mark(readLimit)`, `reset()` returns to that position only while the implementation's contract remains valid. `skip(n)` returns the actual count and may skip fewer values. Bulk `read` likewise returns an actual count, so process only that buffer prefix. `PrintStream` and `PrintWriter` generally record print failures; `checkError()` exposes their error state.

## Reading the Example

The reader and UTF-8 bridge demonstrate character decoding. The byte-array stream demonstrates mark/reset, an actual bulk-read count, and the count returned by `skip`. In-memory print destinations report no error. `Scanner` exposes its pending separator, and the Console check does not block.

## First Mental Model

Bytes are raw computer data; characters are decoded text. A reader turns character data into Java Strings, while a writer sends Java characters outward.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Reader | A source of decoded characters. |
| Writer | A destination for encoded characters. |
| buffering | Reducing underlying I/O operations by transferring data in blocks. |
| charset | A mapping between characters and bytes. |

## Exam Traps

- Closing a wrapper closes the resource it wraps; do not independently reuse the wrapped stream afterward.
- `readLine` returns `null` at end of input, while `Scanner.nextLine` can return an empty String for an empty remainder.
- `Scanner.nextInt()` does not consume the rest of its line.
- A writer may buffer characters until `flush` or `close`.
- `System.console()` commonly returns `null` in IDEs and redirected processes.
- Call `markSupported` before relying on reset, and use the count returned by `skip` or bulk `read`.
- PrintStream and PrintWriter normally expose print failure through `checkError`.

## Quiz

1. What kind of data does a `Reader` present to Java code?

	- [ ] A. Characters
	- [ ] B. Raw bytes only
	- [ ] C. SQL rows
	- [ ] D. Serialized objects only

<details>
<summary>Show answer</summary>

A. A Reader decodes character data; an InputStream handles raw bytes.

</details>

<br>

2. Choose two. What does try-with-resources guarantee?

	- [ ] A. Declared resources are closed.
	- [ ] B. Every `IOException` is automatically handled.
	- [ ] C. Objects are automatically serialized.
	- [ ] D. Resources close in reverse declaration order.

<details>
<summary>Show answer</summary>


A and D. Exceptions may still need to be caught or declared, and serialization is unrelated.

</details>

<br>

3. Given a Scanner over `"7\nJava\n"`, what does `nextLine()` return immediately after `nextInt()` reads `7`?

	- [ ] A. An empty String
	- [ ] B. `Java`
	- [ ] C. `null`
	- [ ] D. It always throws an exception

<details>
<summary>Show answer</summary>

A. The token read leaves the first line separator pending, and `nextLine()` consumes that empty remainder.

</details>

## Debugging

When reading stops, distinguish normal end of input (`readLine()` returns `null`) from an `IOException` or a Scanner exhaustion exception. If `nextLine()` unexpectedly returns empty after a token read, account for the pending line separator. At byte/character boundaries, name the charset explicitly, flush writers, and check `System.console()` for `null`.

## Practice Lab

**Challenge:** Retain the Scanner and charset round trip. Add mark/reset replay, checked skip, a buffer larger than its source, and in-memory PrintStream/PrintWriter error checks. Report Console availability without blocking.

**Completion check:** explain why the first `nextLine()` is empty, why closing the writer matters before decoding its bytes, and why Console code needs a null branch.

**Requirements:**
- Work in this unit's existing Java example; do not add dependencies.
- Make the requested behavior observable through output, a returned value, or a deliberate compiler/runtime result.
- Compile after each change and keep the final example independently runnable.

**Deliverable:** The modified example source and a short note recording the expected and actual result.

**Verify:** Re-run the unit from its own directory and explain the result in terms of this unit's core rule.
