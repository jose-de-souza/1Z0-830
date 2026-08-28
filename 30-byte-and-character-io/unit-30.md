[Index](../README.md)

# Byte and Character I/O

## Goal

Move order-import data through byte and character APIs, choose charsets explicitly, interpret partial reads and end-of-input correctly, compose buffered bridge streams, flush and close outputs, and avoid scanner and console boundary mistakes.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderImportIoApplication
```

Expected output:

```text
UTF-8 bytes/chars: 22/21
Copied equal: true
Rows: [O-500,caf<U+00E9>, O-501,tea]
Acknowledgement: IMPORTED=2
Inspection: mark=true count=3 header=HDR skipped=4 next=O
Scanner: size=2 remainderEmpty=true label=NIGHT BATCH
Print health: false/false text=OK/READY
```

The application renders the accented character as `<U+00E9>` so console encoding cannot obscure the decoded result.

## Vocabulary and Purpose

An `InputStream` reads bytes. An `OutputStream` writes bytes. Bytes represent raw transport data such as an image, compressed payload, or encoded text.

A `Reader` reads characters. A `Writer` writes characters. Character APIs operate after bytes have been decoded or before characters are encoded.

A **charset** defines the mapping between byte sequences and Unicode characters. UTF-8 represents ASCII characters with one byte and many other characters with multiple bytes.

A **bridge** connects byte and character APIs:

- `InputStreamReader` decodes bytes from an `InputStream` into characters.
- `OutputStreamWriter` encodes characters into bytes for an `OutputStream`.

A **buffered wrapper** reduces calls to an underlying resource and can add convenient operations. `BufferedReader` adds `readLine`; `BufferedWriter` accumulates characters before writing them outward.

A **decorator** wraps another stream, reader, or writer to add behavior while retaining the same broad API family.

## Minimal Runnable Example

Decode UTF-8 bytes and read lines:

```java
try (var reader = new BufferedReader(new InputStreamReader(
        input, StandardCharsets.UTF_8))) {
    String line;
    while ((line = reader.readLine()) != null) {
        System.out.println(line);
    }
}
```

Read the wrapper chain from the inside outward:

1. `input` supplies bytes.
2. `InputStreamReader` decodes those bytes as UTF-8 characters.
3. `BufferedReader` buffers characters and exposes line-oriented reading.
4. Closing the outer reader closes the wrapped reader and underlying input.

`readLine()` returns a line without its line terminator. It returns `null` only when the end of input is reached before another character is read.

## Reading the Example

`OrderImportResult` stores an immutable copy of decoded rows and acknowledgement text.

`OrderImportIoService` owns transport operations:

- `encode` converts characters to UTF-8 bytes.
- `copy` transfers all bytes between in-memory streams.
- `importOrders` decodes lines and then encodes acknowledgement text through buffered bridges.
- `inspect` demonstrates `markSupported`, `mark`, `reset`, a bulk read count, `skip`, and single-byte reading.
- `scanCommand` exposes the line separator left after `nextInt`.
- `printHealth` flushes print output, checks error flags, and inspects encoded text.

`OrderImportIoApplication` supplies a two-row payload. The text has 21 UTF-16 code units, but its UTF-8 representation has 22 bytes because U+00E9 uses two UTF-8 bytes.

The implementation uses memory-backed streams so the lesson is deterministic. The same contracts apply to file, socket, process, and other I/O streams, while those resources may also block or fail externally.

## Step-by-Step Execution Trace

Trace the first byte/character boundary:

| Stage | Representation |
| --- | --- |
| Java `String` | 21 UTF-16 code units |
| `getBytes(UTF_8)` | 22 bytes |
| `ByteArrayInputStream` | byte source |
| `InputStreamReader(UTF_8)` | decoded characters |
| `BufferedReader.readLine()` | two row strings |

Trace `inspect("HDR|O-500")`:

1. A three-byte buffer is allocated.
2. `mark(source.length)` records the current position because this stream supports marks.
3. `read(header)` returns `3` and fills the prefix with `HDR`.
4. `reset()` returns to the marked beginning.
5. `skip(4)` advances over `HDR|` and returns actual skipped count `4`.
6. `read()` returns the numeric byte value for `O`, which the application casts to `char` for display.

Trace scanner state:

1. `nextInt()` reads token `2` but does not consume the end of its line.
2. The first `nextLine()` consumes the empty remainder before that line separator.
3. The second `nextLine()` returns `NIGHT BATCH`.

## Language and API Mechanics

### Byte Streams

Core abstract classes are `InputStream` and `OutputStream`. Common concrete and wrapper classes include:

| Class | Role |
| --- | --- |
| `FileInputStream` / `FileOutputStream` | file bytes |
| `ByteArrayInputStream` / `ByteArrayOutputStream` | memory-backed bytes |
| `BufferedInputStream` / `BufferedOutputStream` | buffered byte transport |
| `DataInputStream` / `DataOutputStream` | Java primitive values in binary form |
| `PrintStream` | convenient byte-backed text printing |

Single-byte input returns `int`, not `byte`:

```java
int value = input.read();
```

Values `0` through `255` represent bytes; `-1` means end of input. Returning `int` keeps all unsigned byte values distinct from the EOF sentinel.

Bulk reads return the actual count:

```java
int count = input.read(buffer);
```

A positive result may be smaller than the array length. `-1` means EOF. Process only `buffer[0]` through `buffer[count - 1]`.

Java 9+ convenience methods include `readAllBytes`, `readNBytes`, and `transferTo`. They still may throw `IOException`; `readAllBytes` is unsuitable for unbounded or unexpectedly large input.

### Character Streams

Core abstract classes are `Reader` and `Writer`. Common implementations include:

| Class | Role |
| --- | --- |
| `FileReader` / `FileWriter` | file characters with a charset-capable constructor |
| `StringReader` / `StringWriter` | memory-backed characters |
| `BufferedReader` / `BufferedWriter` | buffered character operations |
| `InputStreamReader` / `OutputStreamWriter` | byte/character bridges |
| `PrintWriter` | convenient character printing |

`Reader.read()` returns a UTF-16 code unit as `int`, or `-1` at EOF. One read does not necessarily equal one Unicode code point because supplementary characters use surrogate pairs.

`BufferedReader.readLine()` removes `\n`, `\r`, or `\r\n` terminators. An empty line returns `""`; EOF returns `null`. Those states are different.

### Encoding and Decoding

Always identify a charset at external text boundaries unless the protocol explicitly defines another mechanism:

```java
new InputStreamReader(input, StandardCharsets.UTF_8);
new OutputStreamWriter(output, StandardCharsets.UTF_8);
```

Using a different decoder can produce replacement characters, incorrect text, or a decoding error. `StandardCharsets` provides guaranteed charsets such as UTF-8 and UTF-16.

For strict malformed-input handling, configure a `CharsetDecoder` with `CodingErrorAction.REPORT`. Convenience decoding often replaces malformed sequences instead of rejecting them.

Encoding a string and later decoding with the same charset is a round trip only for characters representable by that charset and under the selected error policy.

### Buffering, Flushing, and Closing

A buffered output may retain data in memory. `flush()` asks it to forward buffered data without closing. `close()` flushes as part of closure and releases the resource.

Use try-with-resources:

```java
try (var writer = new BufferedWriter(new OutputStreamWriter(
        output, StandardCharsets.UTF_8))) {
    writer.write(text);
}
```

Resources close in reverse declaration order. Closing an outer wrapper normally closes its wrapped resource. Do not expect to keep using the inner resource afterward unless its implementation explicitly allows it, as some memory-backed streams do.

Do not flush after every tiny write unless interactivity or protocol boundaries require it; excessive flushing defeats buffering.

### Mark, Reset, and Skip

Call `markSupported()` before relying on bookmarks. If supported:

```java
input.mark(readLimit);
// read values
input.reset();
```

`readLimit` indicates how many bytes or characters may be read while retaining the mark. Implementations differ. Calling `reset` without a valid mark throws `IOException`.

`skip(n)` returns the actual number skipped and may skip fewer than requested. It does not guarantee exact advancement. Loop or verify the returned count when position matters.

### Scanner

`Scanner` tokenizes text using delimiters and can parse primitives:

```java
scanner.nextInt();
scanner.next();
scanner.nextLine();
```

Token methods and line methods have different boundaries. `nextInt` consumes a numeric token but can leave the line separator pending. `hasNextInt`, `hasNext`, and `hasNextLine` let code test availability before consuming.

A scanner can use an explicit locale and radix. Locale affects numeric token parsing; delimiter patterns remain a separate concern.

`Scanner` suppresses some source `IOException` failures and exposes the last one through `ioException()`.

### Print Streams and Writers

`PrintStream` writes to an `OutputStream`; `PrintWriter` writes characters to a `Writer` or output destination. Both provide `print`, `println`, and `printf`.

Unlike many I/O methods, their print operations generally do not throw `IOException`. They record an internal error state. Call `checkError()` when failure must be detected.

Auto-flush applies only under documented conditions and differs by constructor and operation. Explicitly flush before inspecting a destination when buffered characters must be visible.

### Standard Streams and Console

`System.in` is an `InputStream`; `System.out` and `System.err` are `PrintStream` instances. Closing them can disrupt the entire process, so application code normally does not close the standard streams.

`System.console()` can return `null` in IDEs, test runners, and redirected processes. Always branch before calling console methods:

```java
Console console = System.console();
if (console != null) {
    String value = console.readLine();
}
```

`Console.readPassword()` returns `char[]` so callers can overwrite sensitive characters after use. Do not convert passwords to long-lived strings unnecessarily.

## Comparison Tables

### Byte Versus Character APIs

| Question | Byte API | Character API |
| --- | --- | --- |
| Base input | `InputStream` | `Reader` |
| Base output | `OutputStream` | `Writer` |
| Unit | byte | UTF-16 code unit |
| Text charset applied? | no | already decoded/being encoded at bridge |
| Typical data | images, compressed data, protocols | text |

### Similar Operations

| Operation | Result meaning |
| --- | --- |
| `InputStream.read()` | byte value `0..255`, or `-1` |
| `Reader.read()` | character code unit, or `-1` |
| `read(byte[])` | actual byte count, or `-1` |
| `readLine()` | line without terminator, empty string, or `null` at EOF |
| `skip(n)` | actual amount skipped |
| `transferTo(out)` | long count transferred |

### Scanner Versus BufferedReader

| Concern | `Scanner` | `BufferedReader` |
| --- | --- | --- |
| Token parsing | built in | manual |
| Primitive parsing | built in | parse strings yourself |
| Line reading | yes, with token-boundary caveat | direct `readLine` |
| Speed for simple bulk text | often more overhead | usually lower overhead |
| Delimiter configuration | regex delimiters | not token-based |

## Boundary and Failure Cases

An empty stream returns `-1` from the first `read`. A zero-length buffer can make a bulk read return `0`; do not treat every zero exactly like EOF.

A bulk read is not required to fill its buffer. Network and process streams often return currently available data. Loop until EOF or until the protocol's expected length has been obtained.

Using platform-default charset constructors makes behavior depend on deployment configuration. Specify the protocol charset.

Closing a wrapper closes its delegate. Multiple wrappers around the same underlying stream can interfere if one closes or buffers beyond what another expects.

`readLine` cannot preserve original line terminators because it removes them. Use lower-level reading when exact newline bytes matter.

`Scanner.nextInt()` can throw `InputMismatchException` for the wrong token and `NoSuchElementException` at exhaustion. Test before reading when malformed input is normal.

`System.console()` may be null. Console availability is environment behavior, not evidence that input is absent.

Print streams and writers can suppress output errors. `checkError()` is required when successful delivery matters.

A malformed UTF-8 byte sequence may be replaced under a decoder's default policy. Configure strict reporting at validation boundaries.

## Exam-Level Combinations

Predict EOF handling:

```java
var input = new ByteArrayInputStream(new byte[] { 65 });
System.out.println(input.read());
System.out.println(input.read());
```

The output is `65`, then `-1`.

Use only the valid buffer prefix:

```java
byte[] buffer = new byte[10];
int count = input.read(buffer);
String text = new String(buffer, 0, count, StandardCharsets.UTF_8);
```

Constructing from the entire array could include stale or zero-filled bytes.

Trace wrapper types:

```java
BufferedReader reader = new BufferedReader(
        new InputStreamReader(input, StandardCharsets.UTF_8));
```

`input` supplies bytes, `InputStreamReader` decodes characters, and `BufferedReader` buffers them and adds `readLine`.

Recognize scanner boundaries:

```java
Scanner scanner = new Scanner("7\nORDER\n");
int number = scanner.nextInt();
String first = scanner.nextLine();
String second = scanner.nextLine();
```

`first` is empty and `second` is `ORDER`.

Try-with-resources closes in reverse declaration order:

```java
try (InputStream input = source();
        BufferedInputStream buffered = new BufferedInputStream(input)) {
    // use buffered
}
```

`buffered` closes first and closes `input`; the later explicit close of `input` should be harmless for well-behaved closeable streams.

A `PrintWriter` can report errors only after output operations and flushing propagate failure. Calling `checkError()` also flushes the stream if it is open.

## Practical Design Tradeoffs

Keep byte transport separate from text decoding. A service receiving bytes should know the protocol charset or receive it explicitly; domain parsing should receive decoded text.

Buffer file, socket, or process streams when many small operations are expected. Memory-backed streams generally do not need buffering for performance, but they make wrapper behavior easy to demonstrate.

Choose `BufferedReader` for straightforward line processing and `Scanner` when token parsing, delimiter patterns, locale, or radix support justifies its overhead.

Do not expose open streams casually from application services. Doing so transfers ownership, closure, and error handling to callers. A callback, bounded result, or clearly documented ownership API can be safer.

Use bounded reads for untrusted or network input. `readAllBytes` and unrestricted accumulation can exhaust memory.

Flush at meaningful protocol boundaries and close deterministically. Successful method return before flush does not prove buffered output reached its destination.

## Quiz

1. Which API reads raw bytes?

   - [ ] A. `Reader`
   - [ ] B. `Writer`
   - [ ] C. `InputStream`
   - [ ] D. `Scanner` only

<details>
<summary>Show answer</summary>

C. InputStream reads bytes; Reader reads decoded characters.

[Read more](#byte-streams)

</details>

<br>

2. Why does `InputStream.read()` return `int`?

   - [ ] A. To return all byte values and reserve `-1` for EOF
   - [ ] B. Because bytes cannot be read in Java
   - [ ] C. To decode UTF-8 automatically
   - [ ] D. To return a character count

<details>
<summary>Show answer</summary>

A. Values 0 through 255 represent bytes, while -1 remains distinct as end of input.

[Read more](#byte-streams)

</details>

<br>

3. What must code do after `int count = input.read(buffer)`?

   - [ ] A. Always process the entire buffer.
   - [ ] B. Process only the first `count` entries when count is positive.
   - [ ] C. Assume count equals buffer length.
   - [ ] D. Decode with the platform default charset.

<details>
<summary>Show answer</summary>

B. Bulk reads return the actual count and may fill only part of the array.

[Read more](#byte-streams)

</details>

<br>

4. Which class decodes bytes into characters?

   - [ ] A. `OutputStreamWriter`
   - [ ] B. `InputStreamReader`
   - [ ] C. `ByteArrayOutputStream`
   - [ ] D. `PrintStream`

<details>
<summary>Show answer</summary>

B. InputStreamReader is the byte-input to character-input bridge.

[Read more](#encoding-and-decoding)

</details>

<br>

5. What does `BufferedReader.readLine()` return for an empty line?

   - [ ] A. `null`
   - [ ] B. `-1`
   - [ ] C. An empty string
   - [ ] D. A line-separator string

<details>
<summary>Show answer</summary>

C. An empty line is present data; null means no further line at EOF.

[Read more](#character-streams)

</details>

<br>

6. What should be checked before calling `reset()` on an arbitrary input stream?

   - [ ] A. `markSupported()` and whether a valid mark remains
   - [ ] B. `System.console()`
   - [ ] C. `checkError()`
   - [ ] D. The default locale

<details>
<summary>Show answer</summary>

A. Mark/reset support and read-limit behavior depend on the implementation.

[Read more](#mark-reset-and-skip)

</details>

<br>

7. Immediately after `nextInt()`, why can `nextLine()` return an empty string?

   - [ ] A. Scanner has reached EOF.
   - [ ] B. The numeric token leaves the remainder and separator of that line pending.
   - [ ] C. Integers cannot be followed by text.
   - [ ] D. `nextLine` closes the scanner.

<details>
<summary>Show answer</summary>

B. The line method consumes the empty remainder after the token before the line separator.

[Read more](#scanner)

</details>

<br>

8. Which statement about `PrintWriter` output errors is correct?

   - [ ] A. Every print method throws IOException directly.
   - [ ] B. Errors are generally recorded and exposed through `checkError()`.
   - [ ] C. Errors are impossible after flushing.
   - [ ] D. Closing clears all errors.

<details>
<summary>Show answer</summary>

B. PrintWriter follows an internal error-state model rather than throwing from ordinary print methods.

[Read more](#print-streams-and-writers)

</details>

<br>

9. What is guaranteed about `System.console()`?

   - [ ] A. It is always non-null.
   - [ ] B. It is always null in Java 21.
   - [ ] C. It may be null depending on how the process was launched.
   - [ ] D. It returns a Scanner.

<details>
<summary>Show answer</summary>

C. IDEs and redirected processes commonly have no attached Console.

[Read more](#standard-streams-and-console)

</details>

<br>

10. In what order do try-with-resources declarations close?

   - [ ] A. Declaration order
   - [ ] B. Reverse declaration order
   - [ ] C. Alphabetical order
   - [ ] D. Garbage-collector order

<details>
<summary>Show answer</summary>

B. The most recently declared resource closes first.

[Read more](#buffering-flushing-and-closing)

</details>

## Debugging

When text is corrupted, print the source charset, decoder charset, byte values in hexadecimal, decoded code points, and selected malformed-input policy. Verify encoding and decoding independently.

When input stops unexpectedly, distinguish EOF (`-1` or `null`) from a short positive read, zero-length request, scanner exhaustion, or `IOException`. Record every returned count instead of assuming buffer completion.

When output is missing, identify every buffering layer and flush or close the outermost writer before inspecting the destination. For `PrintStream` and `PrintWriter`, call `checkError()` after output.

When scanner lines appear shifted, record each token method, delimiter, pending line remainder, and `hasNextLine()` result. When console access fails, branch on `System.console() == null` before reading.

## Practice Lab

Extend the order-import transport with bounded validation and explicit ownership.

1. Decode a UTF-8 payload through `InputStreamReader` and `BufferedReader`.
2. Add empty lines and final input without a line terminator; distinguish empty string from EOF.
3. Copy bytes with a small buffer, recording every actual read count.
4. Demonstrate `readNBytes`, `skip`, mark/reset when supported, and behavior after EOF.
5. Encode acknowledgement text through `OutputStreamWriter` and prove why flush or close is required.
6. Configure a strict UTF-8 decoder and reject a malformed byte sequence.
7. Parse tokens and lines with Scanner, including mismatch and exhaustion paths.
8. Test `PrintStream` and `PrintWriter` error-state reporting with a deliberately failing destination.
9. Check Console availability without blocking, and explain safe handling of a password character array.
10. Verify reverse closure order with small recording `Closeable` test doubles.

Keep byte transport, text decoding, domain parsing, and presentation as separate responsibilities. Compile with `javac --release 21 -Xlint:all -Werror *.java`, use bounded in-memory inputs, write exact expected output first, and leave no open resources.
