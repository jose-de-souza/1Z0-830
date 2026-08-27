# Annotations and Java Logging

## Goal

Use required built-in annotations as compile-time contracts and use `java.util.logging` to record leveled, parameterized diagnostic events and failures.

## Run This Unit Independently

```sh
javac -Xlint:all AnnotationsLoggingExample.java
java AnnotationsLoggingExample 42
java AnnotationsLoggingExample invalid
```

## Annotation Contracts

An annotation attaches metadata to a declaration, type use, or other permitted target. It does not execute by itself. Tools, compilers, frameworks, or reflection decide what the metadata means. Annotation elements use restricted compile-time value types, and omitted elements must have defaults.

`@Override` asks the compiler to verify that a method overrides or implements an inherited declaration. `@FunctionalInterface` asks it to verify exactly one abstract interface method, while allowing Object-equivalent, default, static, and private methods. `@Deprecated` marks an API that callers should avoid; `since` and `forRemoval` communicate migration status.

`@SuppressWarnings` suppresses named compiler warnings within its target and should use the smallest possible scope. It does not repair unsafe code. `@SafeVarargs` is permitted on static, final, private, and constructor varargs declarations when their generic varargs implementation is actually safe from heap pollution.

Meta-annotations define annotation behavior. `@Target` restricts legal locations, `@Retention` chooses SOURCE, CLASS, or RUNTIME availability, `@Inherited` affects class-level lookup, and `@Repeatable` enables multiple instances through a container annotation. Runtime reflection sees only annotations retained at RUNTIME.

## Java Logging Basics

`Logger.getLogger(name)` obtains a logger in a dot-separated hierarchy. A log request has a level; both the logger and its handlers filter records. Standard levels from highest to lowest include `SEVERE`, `WARNING`, `INFO`, `CONFIG`, `FINE`, `FINER`, and `FINEST`, with `OFF` and `ALL` as controls.

Parameterized logging such as `logger.log(Level.INFO, "Loaded {0} records", count)` separates the pattern from values and can avoid eager String construction when the record is filtered. Supplier overloads defer message construction. To retain a stack trace, pass the Throwable to a logging overload rather than concatenating only its message.

Handlers publish records to destinations; formatters render them; filters make additional decisions. Parent handlers can cause duplicate output when custom configuration also adds a handler. Do not log passwords, tokens, personal data, or other secrets. Logging is observation, not exception handling: after logging, code must still recover, translate, or propagate deliberately.

## Reading the Example

Identify what each annotation asks a compiler or caller to verify. Then follow one successful and one failed parse. The logger records structured parameters on success and the complete exception on failure, while ordinary program output remains separate.

## First Mental Model

Annotations are machine-readable claims about code. Logging is a stream of diagnostic events filtered by severity and destination. Neither replaces correct control flow.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| annotation | Metadata attached to a permitted program element. |
| retention | How long annotation metadata remains available. |
| logger | A named source of log records. |
| handler | A component that publishes log records to a destination. |

## Exam Traps

- `@Override` detects a signature mistake that otherwise creates an overload.
- `@FunctionalInterface` permits default and static methods.
- `@SuppressWarnings` accepts warning names and does not change runtime behavior.
- A disabled log level can prevent a record from reaching every handler.
- Concatenating `exception.getMessage()` loses stack-trace information.

## Quiz

1. Which annotation asks the compiler to verify an inherited method implementation?

   - [ ] A. `@Override`
   - [ ] B. `@Deprecated`
   - [ ] C. `@SuppressWarnings`
   - [ ] D. `@SafeVarargs`

<details>
<summary>Show answer</summary>

A. A mismatched signature then becomes a compiler error instead of an accidental overload.

</details>

<br>

2. Choose two. Which statements are true of `@FunctionalInterface`?

   - [ ] A. The interface has one abstract method after applicable exclusions.
   - [ ] B. The interface cannot have default methods.
   - [ ] C. The annotation is checked by the compiler.
   - [ ] D. The interface cannot extend another interface.

<details>
<summary>Show answer</summary>

A and C. Default methods do not add abstract-method requirements.

</details>

<br>

3. How should code log an exception when its stack trace matters?

   - [ ] A. Pass the Throwable to an appropriate logging overload.
   - [ ] B. Log only `exception.getMessage()`.
   - [ ] C. Convert the exception to a Boolean.
   - [ ] D. Suppress every warning.

<details>
<summary>Show answer</summary>

A. The Throwable lets the logging system retain and render the complete failure context.

</details>

## Debugging

Compile with `-Xlint:all` and reduce suppression scope until the exact warning is understood. For missing log output, inspect the requested level, logger level, handler levels, parent-handler behavior, and configuration before adding print statements.

## Practice Lab

Declare a runtime-retained `@Owner` annotation and inspect it through reflection. Add a ConsoleHandler with an explicit level, log one deferred message through a Supplier, and log one caught exception with its stack trace.

**Deliverable:** Runnable code plus a table describing the target, retention, and consumer of every annotation and the filtering path of every log record.