[Index](../README.md)

# Annotations and Java Logging

## Goal

Declare custom annotation metadata, process it during compilation with JSR 269, process it again at runtime with reflection, generate Java source, issue compiler diagnostics, invoke discovered behavior, and configure Java Util Logging so levels, parameters, formatting, handlers, and failures remain observable and controlled.

## Vocabulary and Purpose

An **annotation** attaches structured metadata to a declaration, type use, or another permitted program element. It does not execute by itself. A compiler, tool, framework, or runtime reader gives the metadata meaning.

A **meta-annotation** annotates an annotation declaration. `@Target` controls legal locations, `@Retention` controls how long metadata survives, `@Inherited` affects class annotation lookup, and `@Repeatable` permits repeated logical annotations through a container.

A **logger** creates `LogRecord` objects under a hierarchical name. A **level** expresses importance. A **handler** publishes accepted records, a **formatter** converts records to text, and a **filter** can apply additional acceptance logic.

An **annotation processor** is a compiler plug-in that receives a language-model view of source declarations during compilation. It can validate declarations, issue diagnostics, and generate new source, class, or resource files. A **runtime annotation processor** is ordinary application code that reads runtime-retained metadata, builds a model, and performs behavior such as registration, validation, or invocation.

This unit models checkout diagnostics:

| Type | Responsibility |
| --- | --- |
| `BusinessRule` | Repeatable runtime method annotation. |
| `BusinessRules` | Container annotation used for repetition. |
| `StoreComponent` | Inherited runtime class annotation. |
| `RuleSeverity` | Legal enum-valued annotation element type. |
| `PriceRule` | Compiler-verified functional interface. |
| `CheckoutRequest` | Validated checkout input. |
| `CheckoutResult` | Immutable successful result. |
| `BaseCheckoutProcessor` | Annotated base service contract. |
| `CheckoutProcessor` | Applies rules, overrides behavior, and logs outcomes. |
| `BusinessRuleProcessor` | Validates methods and generates a Java rule index during compilation. |
| `GeneratedBusinessRuleIndex` | Compiler-generated source compiled into the application. |
| `RuntimeBusinessRuleRegistry` | Builds the corresponding index from runtime reflection. |
| `RuntimeCheckoutFramework` | Discovers and invokes the annotated checkout operation. |
| `CollectingLogHandler` | Filters and stores accepted records. |
| `DeterministicLogFormatter` | Formats records without timestamps. |
| `CheckoutDiagnosticsApplication` | Configures logging and reads runtime metadata. |

## Run This Unit Independently

Annotation processors must already be compiled before the compiler can execute them. First create clean output directories using the commands for your shell.

**PowerShell:**

```powershell
Remove-Item -Recurse -Force build -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force build/processor, build/classes, build/generated | Out-Null
```

**Command Prompt:**

```bat
if exist build rmdir /s /q build
mkdir build\processor build\classes build\generated
```

**POSIX-compatible shell such as bash/zsh:**

```sh
rm -rf build
mkdir -p build/processor build/classes build/generated
```

The remaining compilation and launch commands are the same in PowerShell, Command Prompt, bash, and zsh. `@application-sources.txt` is a Java compiler argument file, not shell syntax.

```text
javac --release 21 -Xlint:all -Werror -d build/processor BusinessRuleProcessor.java
javac --release 21 -Xlint:all -Werror -cp build/processor -processorpath build/processor -processor BusinessRuleProcessor -s build/generated -d build/classes @application-sources.txt
java -cp build/classes CheckoutDiagnosticsApplication
```

Inspect the generated source using the command for your shell.

**PowerShell:**

```powershell
Get-Content build/generated/GeneratedBusinessRuleIndex.java
```

**Command Prompt:**

```bat
type build\generated\GeneratedBusinessRuleIndex.java
```

**POSIX-compatible shell such as bash/zsh:**

```sh
cat build/generated/GeneratedBusinessRuleIndex.java
```

The second compilation prints NOTE diagnostics for both rules and generates this method:

```java
public static List<String> rules() {
    return List.of(
            "CheckoutProcessor#process:non-negative-total:INFO",
            "CheckoutProcessor#process:audited-checkout:WARNING"
    );
}
```

The application output is:

```text
Failure propagated: negative checkout total
Annotations: component=checkout inherited=true
Rules: non-negative-total/INFO, audited-checkout/WARNING
Processing: generated=[CheckoutProcessor#process:non-negative-total:INFO, CheckoutProcessor#process:audited-checkout:WARNING] runtime=[CheckoutProcessor#process:non-negative-total:INFO, CheckoutProcessor#process:audited-checkout:WARNING] equal=true
Result: CheckoutResult[orderId=O-1301, totalCents=3000]
Logs: [INFO|Processing order O-1301, INFO|Completed order O-1301 total 3000, INFO|Processing order O-1302, WARNING|Checkout failed for O-1302|IllegalStateException]
```

Compile the deliberately invalid fixture. Failure is the expected result:

```text
javac --release 21 -cp build/classes -processorpath build/processor -processor BusinessRuleProcessor -d build/invalid invalid/InvalidBusinessRule.java
```

The processor reports `Business-rule methods must not be private` and prevents successful compilation.

Inspect emitted metadata and generated bytecode:

```text
javap -v -classpath build/classes BusinessRule StoreComponent CheckoutProcessor
javap -public -classpath build/classes GeneratedBusinessRuleIndex
```

Remove the `build` directory after validation.

**PowerShell:**

```powershell
Remove-Item -Recurse -Force build
```

**Command Prompt:**

```bat
rmdir /s /q build
```

**POSIX-compatible shell such as bash/zsh:**

```sh
rm -rf build
```

## Minimal Runnable Example

Declare runtime method metadata:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface BusinessRule {
    String value();
    RuleSeverity severity() default RuleSeverity.INFO;
}
```

Use JUL with parameterized data and an attached failure:

```java
logger.log(Level.INFO, "Processing order {0}", request.orderId());

try {
    processCheckout();
} catch (RuntimeException exception) {
    logger.log(Level.WARNING, "Checkout failed", exception);
    throw exception;
}
```

The annotation supplies metadata. The logger creates diagnostic records. Neither feature replaces the checkout control flow.

Write a source-time processor that claims annotation names:

```java
@SupportedAnnotationTypes({"BusinessRule", "BusinessRules", "StoreComponent"})
@SupportedSourceVersion(SourceVersion.RELEASE_21)
public final class BusinessRuleProcessor extends AbstractProcessor {
    @Override
    public boolean process(
        Set<? extends TypeElement> annotations,
        RoundEnvironment roundEnvironment) {
    // Inspect compiler elements, report diagnostics, and create files.
    return true;
    }
}
```

Write runtime code that turns metadata into dispatch:

```java
List<Method> operations = Arrays.stream(component.getClass().getMethods())
    .filter(method -> method.getAnnotationsByType(BusinessRule.class).length > 0)
    .filter(method -> Arrays.equals(
        method.getParameterTypes(), new Class<?>[] {CheckoutRequest.class}))
    .toList();

CheckoutResult result = (CheckoutResult) operations.getFirst()
    .invoke(component, request);
```

The annotation remains passive metadata. The compile-time processor, runtime framework, and logging calls are ordinary Java code that read it and choose what to do.

## Reading the Example

Read the feature in this order:

1. `RuleSeverity` supplies legal enum constants for annotation elements.
2. `BusinessRule` declares required `value` and defaulted `severity` elements, plus runtime retention, method target, and repeatability.
3. `BusinessRules` supplies the annotation-array container required by `@Repeatable`.
4. `StoreComponent` targets types, survives at runtime, and participates in inherited class lookup.
5. `PriceRule` uses `@FunctionalInterface`, asking the compiler to preserve one abstract method.
6. `BaseCheckoutProcessor` carries `@StoreComponent("checkout")`.
7. `CheckoutProcessor` uses `@Override`, two `@BusinessRule` instances, and a deprecated compatibility method.
8. `BusinessRuleProcessor` runs inside `javac`, validates method shape, expands the repeatable container, and generates `GeneratedBusinessRuleIndex`.
9. `invalid/InvalidBusinessRule` proves that a processor ERROR prevents compilation even when Java syntax and `@Target` are otherwise legal.
10. `RuntimeBusinessRuleRegistry` reads the same repeated metadata from loaded `Class` and `Method` objects.
11. `RuntimeCheckoutFramework` uses `StoreComponent` and `BusinessRule` metadata to select and invoke the checkout operation.
12. `CheckoutProcessor.process` emits parameterized INFO records, one deferred FINE record, and a WARNING record with its Throwable.
13. `CollectingLogHandler` applies handler-level filtering before delegating text conversion to the formatter.
14. `CheckoutDiagnosticsApplication` compares compile-time and runtime indexes, configures logging, and drives success and failure paths through the runtime framework.

## Step-by-Step Execution Trace

### Stage One: Compile the Processor

1. The first `javac` invocation compiles only `BusinessRuleProcessor.java`.
2. Compiler API types such as `AbstractProcessor`, `Element`, and `Filer` come from the JDK's `java.compiler` module.
3. `BusinessRuleProcessor.class` is written to `build/processor`.
4. No application annotation is processed yet; this invocation builds the compiler plug-in itself.
5. The processor can now be loaded by a later compiler invocation.

### Stage Two: Run the Processor

1. The second `javac` receives the application source files.
2. `-processorpath build/processor` tells the compiler where processor implementations live.
3. `-processor BusinessRuleProcessor` selects this processor explicitly.
4. The compiler parses source and enters symbols before processing begins.
5. The processor receives language-model elements, not loaded application `Class` objects.
6. It walks roots and enclosed declarations and finds the repeated rule container on `process`.
7. It expands both nested annotation mirrors and reads explicit plus defaulted values.
8. It verifies that the target is a non-private method with exactly one parameter.
9. `Messager` emits one NOTE diagnostic for each indexed rule.
10. `Filer.createSourceFile` writes `GeneratedBusinessRuleIndex.java` under `build/generated`.
11. The generated source causes another processing round.
12. No new business rules appear, so the processor does not create another index.
13. The compiler compiles original and generated sources into `build/classes`.

### Compile-Time Failure Path

1. A separate compilation presents `invalid/InvalidBusinessRule.java` to the processor.
2. The annotation is on a method, so its `@Target` rule is satisfied.
3. The custom framework contract is still invalid because the method is private.
4. `Messager.printMessage(ERROR, ...)` attaches a diagnostic to that method.
5. `javac` exits unsuccessfully and does not produce a usable application class.
6. The failure occurs before runtime because the custom rule was moved into compilation.

### Runtime Discovery and Invocation

1. The application creates a `CheckoutProcessor` object.
2. `RuntimeCheckoutFramework.run` obtains its runtime `Class`.
3. `getAnnotation(StoreComponent.class)` follows the inherited class annotation and verifies component kind `checkout`.
4. `getMethods()` supplies public candidate methods.
5. The framework retains methods carrying one or more runtime `BusinessRule` annotations.
6. It checks parameter and return types explicitly.
7. Exactly one method remains, so the framework calls `Method.invoke`.
8. Successful invocation returns `CheckoutResult` after a checked cast.
9. Failed invocation arrives wrapped in `InvocationTargetException`.
10. The framework unwraps and rethrows the original runtime failure so callers see checkout behavior rather than reflection plumbing.

### Logger Configuration

1. The application obtains logger `store.checkout.unit39`.
2. `setUseParentHandlers(false)` prevents records from also reaching ancestor console handlers.
3. The logger level becomes `ALL`, allowing every standard level past the logger gate.
4. `CollectingLogHandler` is assigned level `INFO`.
5. `DeterministicLogFormatter` is assigned to that handler.
6. The handler is added to the logger.

### Successful Checkout

1. The processor logs INFO with order ID `O-1301` as parameter `{0}`.
2. The processor requests a FINE supplier message.
3. The logger permits FINE, but the handler rejects it because FINE is below INFO.
4. The shipping rule adds 500 cents to 2500.
5. The total remains non-negative.
6. A second INFO record carries ID and explicit cents text as parameters.
7. The processor returns total 3000.

### Failed Checkout

1. The processor logs INFO for `O-1302`.
2. Its rule returns -1.
3. The processor throws `IllegalStateException`.
4. The catch block logs WARNING and passes the exception as the record's Throwable.
5. The same exception is rethrown; logging does not swallow it.
6. The application catches it only to keep the demonstration running.

### Annotation Lookup

1. `CheckoutProcessor` does not directly declare `StoreComponent`.
2. Its superclass does, and the annotation type has `@Inherited`.
3. Class lookup therefore yields component value `checkout`.
4. Method lookup obtains `process(CheckoutRequest)`.
5. `getAnnotationsByType(BusinessRule.class)` expands the repeatable container.
6. The two rule annotations appear with default INFO and explicit WARNING severity.

## Annotation Declaration Syntax

An annotation type uses `@interface`:

```java
public @interface BusinessRule {
    String value();
    RuleSeverity severity() default RuleSeverity.INFO;
}
```

Its parameterless declarations are **elements**, not ordinary methods. Elements may declare defaults. An element without a default is required at every use.

Legal element types are limited to:

- Primitive types except `void`.
- `String`.
- `Class` or parameterized Class forms such as `Class<? extends Service>`.
- Enum types.
- Annotation types.
- One-dimensional arrays of legal element types.

Wrapper types, arbitrary domain objects, multidimensional arrays, method parameters, type parameters, and `throws` clauses are not legal annotation-element forms.

Defaults must be compile-time-compatible annotation values. `null` is not a legal annotation element value or default.

## Annotation Use Syntax

Supply named elements with `name = value`:

```java
@BusinessRule(value = "audited-checkout", severity = RuleSeverity.WARNING)
```

When the only supplied element is named `value`, omit its name:

```java
@StoreComponent("checkout")
```

The shorthand does not apply to an arbitrary element name. If more than one element is supplied, name each one.

Array-valued elements accept braces:

```java
@RolesAllowed({"operator", "auditor"})
```

A one-element array may omit braces:

```java
@RolesAllowed("operator")
```

Element values must satisfy compile-time annotation-value rules. A runtime variable cannot supply an annotation element.

## Annotation Locations

Java distinguishes declaration annotations from type-use annotations.

A declaration annotation can target classes, methods, fields, parameters, constructors, local variables, packages, modules, annotation types, record components, or type parameters according to `ElementType`.

A `TYPE_USE` annotation may appear wherever a type is used:

```java
List<@NonEmpty String> names;
@Readonly CheckoutResult result;
```

Its meaning still depends on a consumer. Merely placing `@NonEmpty` does not create validation.

`@Target` with no elements, written `@Target({})`, makes an annotation usable only as a member inside another annotation. Omitting `@Target` allows the annotation wherever annotations are otherwise syntactically permitted, except some type contexts governed specifically by `TYPE_USE` and `TYPE_PARAMETER`.

## Retention Policies

`@Retention` accepts one `RetentionPolicy`:

| Policy | Source file | Class file | Runtime reflection |
| --- | --- | --- | --- |
| `SOURCE` | Yes | No | No |
| `CLASS` | Yes | Yes | No |
| `RUNTIME` | Yes | Yes | Yes |

`CLASS` is the default when `@Retention` is absent.

Use SOURCE for compiler or source-tool hints that need not enter bytecode. Use CLASS when bytecode tools need metadata but runtime lookup does not. Use RUNTIME only when running code genuinely consumes the annotation.

Runtime retention makes metadata available; it does not automatically scan classes or invoke behavior.

`javap -v` distinguishes runtime-visible and runtime-invisible annotation attributes in class files.

## Target Compatibility

The repeatable annotation and its container need compatible target declarations. If `BusinessRule` targets methods, `BusinessRules` must be legal at least everywhere the repeated annotation is legal.

Several meta-annotation relationships are checked by the compiler. A malformed repeatable pair can fail because its retention is shorter, its target is too narrow, or its `value` element is not the correct annotation array.

Choose the narrowest target matching intended use. A method-only business rule should not silently become valid on fields and packages.

Record component annotations can propagate to generated field, accessor, or constructor parameter locations when their declared targets permit those locations.

## Repeatable Annotations

`@Repeatable` names a container annotation:

```java
@Repeatable(BusinessRules.class)
public @interface BusinessRule {
    String value();
}

public @interface BusinessRules {
    BusinessRule[] value();
}
```

Source code may repeat the contained annotation:

```java
@BusinessRule("non-negative-total")
@BusinessRule("audited-checkout")
public CheckoutResult process(...) { ... }
```

The class file represents repetition through the container form. Reflection methods differ:

- `getAnnotation(BusinessRule.class)` looks for a directly represented single annotation and may return null for the container form.
- `getAnnotationsByType(BusinessRule.class)` understands repeatable annotations and expands the container.
- `getDeclaredAnnotationsByType` limits lookup to directly declared metadata.

Explicitly writing the container and simultaneously repeating its contained annotation can create illegal or confusing forms. Prefer one style.

## Inherited Annotations

`@Inherited` affects runtime lookup of class annotations through superclass inheritance:

```java
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface StoreComponent { ... }
```

It does not generally propagate annotations through:

- Implemented interfaces.
- Annotated methods.
- Annotated fields.
- Constructor declarations.
- Parameter declarations.

`Class.getAnnotation` and related lookup methods honor inherited class annotations. `getDeclaredAnnotation` asks only about the current class and therefore does not.

An annotation on an overridden superclass method is not inherited onto the overriding method merely because the annotation type has `@Inherited`.

## Built-In `@Override`

`@Override` asks the compiler to verify that a method overrides a superclass method or implements an interface method:

```java
@Override
public CheckoutResult process(CheckoutRequest request) { ... }
```

Without it, a misspelled name or changed parameter could create an unrelated overload. With it, the mismatch is a compile error.

The annotation is SOURCE-retained. Runtime reflection does not need it because method relationships are already encoded by class structure.

Use it consistently, including interface method implementations. It documents intent and converts signature drift into immediate feedback.

## Built-In `@FunctionalInterface`

`@FunctionalInterface` asks the compiler to verify exactly one abstract method after language rules are applied:

```java
@FunctionalInterface
public interface PriceRule {
    int apply(int subtotalCents);
}
```

Default, static, and private methods do not add abstract-method requirements. Public methods matching Object methods do not count toward the functional descriptor.

A functional interface may inherit its one effective abstract method. Compatible inherited declarations can represent one descriptor; incompatible abstract methods make the interface non-functional.

The annotation is optional for lambda compatibility. A structurally functional interface works without it, but the annotation protects the intended contract from future abstract-method additions.

## Built-In `@Deprecated`

`@Deprecated` marks an API callers should avoid:

```java
@Deprecated(since = "39", forRemoval = false)
public int legacyTotal(int subtotalCents) { ... }
```

`since` is descriptive text, not a numeric comparison. `forRemoval = true` communicates stronger intent that removal is planned. Neither value automatically removes or blocks the API.

Use documentation to identify the replacement and migration behavior. The compiler can issue deprecation or removal warnings at call sites.

Deprecation is a compatibility tool, not an implementation substitute. Keep the old path correct while consumers migrate.

## Built-In `@SuppressWarnings`

`@SuppressWarnings` asks tools to suppress named warning categories in its scope:

```java
@SuppressWarnings("deprecation")
void compatibilityTest() {
    processor.legacyTotal(1000);
}
```

It does not change bytecode behavior or make unsafe code safe. Warning names are compiler and tool conventions; common javac keys include `deprecation`, `unchecked`, `rawtypes`, and `serial`.

Use the smallest scope containing the understood warning. A class-wide `@SuppressWarnings("all")` can hide unrelated regressions.

Prefer repairing the cause. Suppress only when the operation is intentional, verified, and cannot be expressed without the warning.

## Built-In `@SafeVarargs`

`@SafeVarargs` is a programmer assertion about generic or parameterized varargs array use. It is permitted on static, final, private methods and constructors, where overriding cannot invalidate the promise.

A safe implementation neither stores incompatible values into the varargs array nor exposes it to code that might do so. The annotation suppresses relevant declaration and call-site warnings; the JVM does not enforce the promise.

It is not needed for reifiable element types such as `String...`. It does not belong on an ordinary overridable instance method.

Generic varargs and heap pollution were developed in Unit 37. Here, the annotation belongs in the broader family of compiler-facing contracts.

## Other Standard Meta-Annotations

`@Documented` asks documentation tools such as Javadoc to include uses of an annotation in generated API documentation.

`@Native` marks a constant field whose value may be referenced from native code tools.

Meta-annotations affect tooling and lookup rules, not domain behavior by themselves. Document who consumes each custom annotation and what happens when it is absent or malformed.

## An Annotation Has No Behavior by Itself

This declaration does not register, validate, construct, persist, log, or invoke anything:

```java
@StoreComponent("checkout")
public abstract class BaseCheckoutProcessor {
}
```

It contributes metadata to a program element. Behavior appears only when another program reads that metadata.

There are three common consumers:

| Consumer time | Representation | Typical work |
| --- | --- | --- |
| Source or compilation time | Syntax trees or `javax.lang.model` elements | Validate source, generate source/resources, issue diagnostics. |
| Class-file tool time | Bytecode attributes | Index classes, transform bytecode, build documentation. |
| Runtime | `Class`, `Method`, `Field`, `Constructor`, annotation proxies | Register components, map fields, build routes, invoke methods. |

An annotation-driven tool is therefore a pipeline:

```mermaid
flowchart LR
    A[Annotated declaration] --> B[Metadata reader]
    B --> C[Validated model]
    C --> D[Generated artifact or runtime action]
```

When behavior seems hidden, find B. Ask which API reads the annotation, when it runs, how it discovers classes, and what ordinary Java operation it performs afterward.

## Compile-Time and Runtime Processing

The unit deliberately processes `BusinessRule` twice.

The compile-time processor sees source declarations through the compiler model. It rejects unsupported method shapes and generates a strongly typed index. The generated class becomes ordinary application bytecode.

The runtime registry sees loaded classes through reflection. It reads runtime-retained annotation instances and builds an index in memory. The runtime framework then selects a method and calls `Method.invoke`.

The output compares both indexes:

```text
generated=[CheckoutProcessor#process:non-negative-total:INFO, ...]
runtime=[CheckoutProcessor#process:non-negative-total:INFO, ...]
equal=true
```

Agreement is not automatic. Both consumers implement their own interpretation of defaults, repetition, inheritance, ordering, and method shape. A real system should define one contract and test every implementation against it.

## JSR 269 Processing Model

JSR 269 is Java's standard annotation-processing API. Its main packages are:

- `javax.annotation.processing` for processor lifecycle, rounds, diagnostics, and generated files.
- `javax.lang.model` for declarations and types represented by the compiler.
- `javax.tools` for file objects, locations, and diagnostics shared by compiler tools.

A processor normally extends `AbstractProcessor`:

```java
public final class BusinessRuleProcessor extends AbstractProcessor {
    @Override
    public boolean process(
            Set<? extends TypeElement> annotations,
            RoundEnvironment roundEnvironment) {
        return true;
    }
}
```

`processingEnv` is initialized by the compiler before processing. It exposes:

| Service | Purpose |
| --- | --- |
| `getElementUtils()` | Declaration names, documentation, packages, defaults, and element operations. |
| `getTypeUtils()` | Type equality, assignability, subtyping, erasure, and type operations. |
| `getFiler()` | Create generated source, class, and resource files. |
| `getMessager()` | Attach NOTE, WARNING, or ERROR diagnostics to source elements. |
| `getOptions()` | Read processor options supplied with `-Akey=value`. |
| `getSourceVersion()` | Read the source version selected for this compilation. |

This is a supported compiler plug-in API. It does not require parsing source text with regular expressions.

## Why the Processor Compiles First

The compiler cannot execute Java source as a processor. It must load an already compiled processor class.

That creates two build roles:

```text
BusinessRuleProcessor.java
    -> first javac
    -> build/processor/BusinessRuleProcessor.class

application .java files
    -> second javac loads BusinessRuleProcessor.class
    -> generated source plus application classes
```

Large builds usually place annotations and processors in separate modules or artifacts. An application depends on the annotation API, while its compiler processor path contains the processor implementation. This separation also prevents the processor's compiler dependencies from becoming accidental runtime dependencies.

Compiling every file with one `javac *.java` command does not make the source processor available early enough to process that same compilation. Build tools hide the stages, but they cannot remove the dependency ordering.

## Processor Discovery

This unit selects the processor explicitly:

```text
-processorpath build/processor -processor BusinessRuleProcessor
```

Packaged processors are commonly discovered through the service-provider resource:

```text
META-INF/services/javax.annotation.processing.Processor
```

The resource contains the processor's fully qualified class name. `javac` searches the processor path, uses service loading, and instantiates providers.

Explicit selection is valuable while learning because processor activation is visible. Service discovery is valuable for reusable processor JARs. Build tools may also expose dedicated processor dependency configurations.

The class path resolves types used by application source. The processor path loads compiler plug-ins. They can contain overlapping artifacts, but they answer different questions and should be configured intentionally.

## Supported Annotation Types

The processor declares which annotation names it understands:

```java
@SupportedAnnotationTypes({"BusinessRule", "BusinessRules", "StoreComponent"})
```

The names are canonical annotation type names. A packaged annotation would use a value such as `com.example.BusinessRule`. The wildcard `"*"` claims interest in every annotation and is usually too broad for one focused processor.

`@SupportedSourceVersion(RELEASE_21)` reports the language version understood by the processor. A processor may instead override `getSupportedSourceVersion`.

The `annotations` argument to `process` contains annotation types present in the current round that match supported names. `RoundEnvironment` answers which program elements participate.

Returning `true` means this processor claims the matched annotations so later processors are not asked to process them. Returning `false` leaves them unclaimed. Claiming coordinates processors; it does not remove metadata from source or bytecode.

With strict processing lint, a custom annotation left unclaimed can produce a warning. Unit 39 claims `StoreComponent` even though this processor generates indexes only for business rules, making ownership explicit for this compilation.

## Compiler Elements Are Not Reflection Objects

During source processing, application classes may not exist yet. Loading them with `Class.forName` is therefore the wrong model.

The compiler exposes `Element` declarations:

| Element kind | Common specialized interface |
| --- | --- |
| Class, interface, enum, record, annotation | `TypeElement` |
| Method or constructor | `ExecutableElement` |
| Field, enum constant, parameter, local variable | `VariableElement` |
| Module | `ModuleElement` |
| Package | `PackageElement` |
| Record component | `RecordComponentElement` |

Types are represented by `TypeMirror`, with forms such as declared, primitive, array, wildcard, executable, type variable, intersection, union, null, and no type.

Use `Elements` and `Types` for semantic questions:

```java
TypeMirror expected = elements.getTypeElement("CheckoutRequest").asType();
boolean accepted = types.isSameType(parameter.asType(), expected);
```

Comparing `toString()` output is suitable for display, not robust semantic type validation. Names can be imported, nested, generic, or unresolved in ways that text comparison mishandles.

## RoundEnvironment and Roots

Processing occurs in rounds. `roundEnvironment.getRootElements()` returns top-level declarations compiled in the current round. Generated source can become a root in a later round.

Useful queries include:

```java
roundEnvironment.getElementsAnnotatedWith(annotationType)
roundEnvironment.getRootElements()
roundEnvironment.processingOver()
roundEnvironment.errorRaised()
```

The unit recursively walks each root's enclosed elements because it wants to explain direct mirror inspection, including the repeatable container representation.

Do not assume every interesting declaration is a top-level root. Methods, fields, nested classes, parameters, and record components appear below roots.

`processingOver()` identifies the final round. Generating source in that final round is too late for normal subsequent processing. Generate as soon as required inputs are available.

## Processing Rounds

Suppose round 1 sees `CheckoutProcessor` and generates `GeneratedBusinessRuleIndex`.

```text
round 1 roots: application source
round 1 output: GeneratedBusinessRuleIndex.java

round 2 roots: GeneratedBusinessRuleIndex
round 2 output: none

final round: processingOver = true
```

Another processor could annotate its generated type and trigger further work. Processing continues until a round produces no new source or class files, followed by a final round.

A processor must be round-aware. Unit 39 uses a `generated` flag and returns immediately after creating one index. Without that guard, it could attempt to recreate the same file and receive `FilerException`.

Do not assume all relevant types are complete in the first round when processors cooperate through generated source. Delay only the work that truly depends on later generated declarations.

## AnnotationMirror and AnnotationValue

Source-time annotation data appears as `AnnotationMirror`, not as a runtime annotation proxy.

```java
for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
    TypeMirror annotationType = mirror.getAnnotationType();
}
```

`mirror.getElementValues()` returns only explicitly supplied values. The unit uses:

```java
processingEnv.getElementUtils().getElementValuesWithDefaults(mirror)
```

That distinction explains why `@BusinessRule("non-negative-total")` still produces severity INFO. The default belongs to the annotation declaration and must be included by the consumer when its model requires complete values.

An `AnnotationValue` can hold a primitive wrapper, String, type mirror, variable element for an enum constant, annotation mirror, or list of annotation values. Consumers must handle the declared element type rather than guessing from rendered text.

The unit converts an enum constant `VariableElement` to its simple name. A richer generated model could preserve the enum type and emit a direct enum reference.

## Repeatable Metadata in the Compiler Model

Repeated source syntax is represented through its container annotation. A processor that checks only mirrors named `BusinessRule` can miss two repeated declarations represented as one `BusinessRules` mirror.

The unit handles both forms:

```java
if (name.equals("BusinessRule")) {
    addRule(element, mirror, entries, origins);
} else if (name.equals("BusinessRules")) {
    annotationArray(mirror).forEach(
            repeated -> addRule(element, repeated, entries, origins));
}
```

The container's `value` is an annotation array. In the compiler model, that becomes a list of `AnnotationValue`; each nested value contains an `AnnotationMirror`.

Runtime reflection offers `getAnnotationsByType` to flatten this representation. JSR 269 consumers must understand the compiler API methods they select and should test direct, repeated, and explicit-container forms.

## Validation with Messager

An annotation target can be legal Java while still violating a framework contract. `@BusinessRule` permits methods generally, but this processor requires one non-private method parameter.

```java
processingEnv.getMessager().printMessage(
        Diagnostic.Kind.ERROR,
        "Business-rule methods must not be private",
        method);
```

Attaching the diagnostic to an element lets the compiler show a source location. Overloads can attach diagnostics to a particular annotation mirror or value for greater precision.

Diagnostic kinds include:

| Kind | Effect |
| --- | --- |
| `NOTE` | Informational compiler message. |
| `WARNING` | Warning not tied to a mandatory language rule. |
| `MANDATORY_WARNING` | Warning the compiler must report under applicable rules. |
| `ERROR` | Compilation failure. |
| `OTHER` | Tool-defined diagnostic. |

Throwing an unchecked exception from a processor usually produces a poor compiler failure. Report user-correctable source problems through `Messager`; reserve exceptions for processor defects or unrecoverable infrastructure failures.

The invalid fixture is important because a validator is not proven by valid input alone.

## Generation with Filer

`Filer` owns files created by processors:

```java
JavaFileObject source = processingEnv.getFiler().createSourceFile(
        "GeneratedBusinessRuleIndex", originatingElements);
```

Processors can create:

- Source files with `createSourceFile`.
- Class files with `createClassFile`.
- Resources with `createResource` in supported locations.

Prefer generated source over hand-written bytecode unless bytecode generation has a clear need. Generated Java is inspectable, debuggable, and checked by the compiler.

Use the Writer or output stream exactly once and close it. The generated source must be valid for the active source level and package structure.

The Filer prevents arbitrary overwrite behavior. A processor should not edit user source or recreate the same generated path in one compilation. Standard JSR 269 is additive: validate declarations and create new artifacts.

## Originating Elements and Build Correctness

The optional elements passed to `createSourceFile` state which source declarations caused generation. The unit passes each annotated method as an origin.

Build tools can use origins to understand dependencies between source and generated output. That matters for incremental compilation: changing or deleting an annotated declaration must invalidate the generated index that depended on it.

One aggregate file derived from many origins is harder to update incrementally than one generated file per origin. Production processor design should choose an aggregation strategy that matches the build tool's incremental model.

Generated output belongs in build directories, not beside hand-written source. A clean build must be able to delete and recreate it completely.

## Generated Source Becomes Ordinary Code

After generation, there is no special runtime status:

```java
List<String> generatedRules = GeneratedBusinessRuleIndex.rules();
```

The application calls a normal static method in a normal class file. The source processor does not need to run in production, and reflection is not required to read this index.

This approach can move work from startup to compilation, improve runtime type safety, and reduce scanning. Its cost is a more complex build and generated API that must remain synchronized with source semantics.

Generated code should be deterministic. Stable ordering and formatting avoid noisy builds and make outputs testable. Do not include timestamps or machine-specific paths unless they are required inputs.

## Processor Options

Processors can declare supported options and receive values passed as `-Akey=value`:

```text
javac -AruleIndexClass=StoreRuleIndex ...
```

Override `getSupportedOptions` or use `@SupportedOptions`. Unknown or unclaimed options can trigger lint warnings.

Options are strings. Parse and validate them explicitly, report invalid values clearly, and give deterministic defaults. Avoid making generated output depend silently on ambient machine state.

Options can choose naming, strictness, or output policy. They should not become an untyped replacement for a coherent processor contract.

## Processor Packaging and Modules

A reusable processor is commonly packaged separately from its annotation API:

```text
annotation-api
    BusinessRule.class

annotation-processor
    BusinessRuleProcessor.class
    META-INF/services/javax.annotation.processing.Processor

application
    CheckoutProcessor.java
```

With JPMS, a processor module can provide `javax.annotation.processing.Processor` using a `provides ... with ...` directive. Build tools still need to put that provider where compiler processing can discover it.

Do not force application runtime code to carry compiler implementation classes unless runtime behavior genuinely uses them. The compile-time processor belongs to the build path; runtime registries belong to the runtime path.

## What Standard Processors Cannot Do

Standard JSR 269 processors can inspect the language model, issue diagnostics, and create files. They do not have a standard supported API for rewriting an existing method body or injecting fields directly into a user class.

Tools that appear to modify existing classes may use compiler-specific syntax-tree APIs, bytecode transformation, Java agents, build plug-ins, or generated subclasses and proxies. Those mechanisms have different portability and lifecycle tradeoffs.

When examining an annotation tool, identify its mechanism precisely:

- Source generation.
- Bytecode generation or transformation.
- Reflection.
- Dynamic proxies.
- Subclass generation.
- Build-time indexing.
- Runtime scanning.

The annotation syntax alone does not reveal which one is used.

## Runtime Annotation Registry

`RuntimeBusinessRuleRegistry` performs ordinary reflective scanning:

```java
for (Method method : componentType.getDeclaredMethods()) {
    for (BusinessRule rule : method.getAnnotationsByType(BusinessRule.class)) {
        entries.add(componentType.getSimpleName() + "#" + method.getName()
                + ":" + rule.value() + ":" + rule.severity());
    }
}
```

The registry sorts methods because reflection does not promise source declaration order. It copies the result so callers cannot mutate internal state.

Runtime scanning requires a discovery boundary. Reflection does not provide one global `find every class carrying this annotation` operation. A framework needs known classes, configured packages plus a classpath scanner, a module graph, generated indexes, service loading, or another registration mechanism.

The unit passes `CheckoutProcessor.class` directly. The compile-time generated index illustrates another discovery strategy.

## Runtime Annotation-Driven Invocation

`RuntimeCheckoutFramework` turns metadata into behavior through five explicit steps:

1. Accept an existing component object.
2. Verify its inherited `StoreComponent` metadata.
3. Enumerate public methods.
4. Filter by rule metadata and Java signature.
5. Invoke exactly one matching operation.

The framework rejects zero or multiple candidates. That validation prevents arbitrary reflective choice when metadata is ambiguous.

`Method.invoke` takes an object receiver followed by arguments and returns Object. The framework must cast the result. Reflection moves some compile-time checks into runtime framework code, so validation quality matters.

Access checks still apply. Public methods are used here. Deep access to non-public members can require `setAccessible`, package openness under JPMS, or generated access code, each with security and encapsulation consequences.

## Reflective Failure Semantics

Reflection distinguishes framework failures from invoked-business failures:

| Failure | Meaning |
| --- | --- |
| `IllegalAccessException` | Framework cannot access the selected member. |
| `IllegalArgumentException` | Receiver or arguments do not match invocation requirements. |
| `InvocationTargetException` | Selected method ran and threw; original failure is its cause. |

The unit unwraps `InvocationTargetException`:

```java
Throwable cause = exception.getCause();
if (cause instanceof RuntimeException runtimeException) {
    throw runtimeException;
}
```

Without unwrapping, callers would see reflection plumbing instead of `IllegalStateException("negative checkout total")`. A larger framework may translate failures, but it must preserve the cause and define that policy explicitly.

Do not catch every reflective failure and return null. That erases the distinction between no result, configuration defects, access defects, and business exceptions.

## Compile-Time Versus Runtime Tradeoffs

| Concern | Compile-time processing | Runtime processing |
| --- | --- | --- |
| Input model | `Element` and `TypeMirror` | Loaded `Class` and reflective members |
| Retention needed | SOURCE can be enough | RUNTIME required |
| Error timing | Compilation | Startup or first use |
| Output | Diagnostics, generated source/class/resource | Objects, registrations, proxies, invocation |
| Discovery cost | Paid during build | Paid during runtime scanning or lookup |
| Dynamic class availability | Limited to compilation inputs | Can react to runtime class path and configuration |
| Type safety | Generated code is compiler-checked | Framework validates reflective assumptions |
| Deployment need | Processor can be absent | Runtime engine must be present |

Many systems combine both. A source processor or build-time index records candidates, while runtime code loads configuration, creates objects, and invokes behavior.

## How Larger Frameworks Use These Mechanics

A dependency-injection tool can be decomposed into ordinary steps:

1. Discover classes marked as components.
2. Build definitions describing constructors and dependencies.
3. Validate duplicate names and missing dependencies.
4. Order construction by dependency relationships.
5. Invoke constructors or factory methods.
6. Store instances in a map keyed by name or type.
7. Return or inject those instances at requested points.

A persistence mapper can likewise be decomposed:

1. Discover classes marked as entities.
2. Read table, identifier, and column metadata.
3. Validate identifiers and supported field types.
4. Build a mapping model.
5. Generate or assemble SQL.
6. Bind object values to JDBC parameters.
7. Execute SQL.
8. Read result columns.
9. Construct and populate objects.
10. Track identity and changes if the design requires it.

Annotations contribute names and options to these algorithms. Object construction still uses constructors, factories, reflection, method handles, or generated code. Persistence still uses SQL and JDBC. Logging still creates records and publishes them through handlers.

Unit 43 will make these steps visible in two deliberately small processors, `springboot-mini` and `jpa-mini`, inside the complete application. Unit 39 supplies the mechanics needed to read that code without treating annotation-driven behavior as unexplained magic.

## Designing Custom Annotation Contracts

Start from the processor's model, not from decorative syntax.

Ask:

1. What declarations are meaningful targets?
2. Which element values are required, and which defaults remain safe as the API evolves?
3. Which consumer reads the metadata, and at what phase?
4. What invalid states can be rejected during compilation?
5. What must remain runtime-configurable?
6. Is repetition meaningful, and how are repeated values combined?
7. Does inheritance match domain semantics or hide ownership?
8. What generated or runtime model results?
9. How are duplicate names and ambiguous matches handled?
10. How will failures point back to the annotated declaration?

Prefer small, orthogonal annotations over one annotation with many unrelated switches. Avoid defaults that silently change security, transaction, or persistence behavior.

Document whether an annotation is declarative intent, validation input, generation input, runtime configuration, or merely documentation. The same syntax can serve very different contracts.

## Logging Architecture

Java Util Logging, JUL, centers on `java.util.logging`:

```text
application call
    -> Logger level and Filter
    -> LogRecord
    -> each Handler level and Filter
    -> Handler Formatter
    -> destination
```

A logger decides whether a request becomes a record. Each attached or inherited handler independently decides whether to publish that record. A record accepted by the logger can still be rejected by every handler.

Handlers include `ConsoleHandler`, `FileHandler`, `SocketHandler`, `MemoryHandler`, and custom handlers. A formatter controls text representation, while a filter returns true or false for one candidate record.

Logging is an observability mechanism. Code must still recover, translate, retry, or propagate failures according to its contract.

## Logger Names and Hierarchy

Logger names conventionally use dot-separated namespaces:

```java
Logger.getLogger("store.checkout")
Logger.getLogger("store.checkout.payment")
```

Named loggers form a hierarchy. `store.checkout.payment` has ancestors `store.checkout`, `store`, and the root logger named `""` when those nodes exist or are resolved by the logging manager.

A logger with null level inherits its effective level from the nearest ancestor with a level. Handler levels do not inherit in the same manner; each handler has its configured threshold.

By default, a record can propagate to parent handlers. `setUseParentHandlers(false)` stops that path for the logger, preventing duplicate console plus custom output when deliberate isolation is required.

`Logger.getLogger` may return an existing logger with the same name. Reconfiguration code must avoid accidentally adding duplicate handlers on repeated initialization.

## Standard Levels

From highest conventional severity to lowest:

| Level | Typical meaning |
| --- | --- |
| `SEVERE` | Major service or operation failure. |
| `WARNING` | Problem requiring attention or degraded behavior. |
| `INFO` | Significant normal lifecycle event. |
| `CONFIG` | Static configuration detail. |
| `FINE` | Diagnostic detail. |
| `FINER` | More detailed tracing. |
| `FINEST` | Most detailed tracing. |

`OFF` disables logging and `ALL` permits every level at that gate. Levels have integer values, and filtering compares those values.

Choose levels by operational meaning, not by how interesting a message was while writing code. Stable level policy lets production configurations separate routine events from actionable failures.

## Logger and Handler Filtering

In the unit:

```java
logger.setLevel(Level.ALL);
handler.setLevel(Level.INFO);
```

The FINE request passes the logger threshold but fails the handler threshold. It appears nowhere because no other handler receives it.

A custom `Filter` can inspect the complete `LogRecord`, including logger name, level, message pattern, parameters, source, and Throwable:

```java
handler.setFilter(record -> record.getLevel().intValue()
        >= Level.WARNING.intValue());
```

Both level and filter must accept a record. Filters should be fast, deterministic, and free of logging recursion.

For missing output, inspect every gate in order rather than raising all levels blindly.

## Parameterized and Deferred Messages

Parameterized logging separates a pattern from values:

```java
logger.log(Level.INFO, "Processing order {0}", orderId);
logger.log(Level.INFO, "Completed order {0} total {1}", parameters);
```

JUL formatters commonly apply `MessageFormat`, whose numeric and date rendering can depend on locale. The unit converts cents to explicit text before supplying it so exact diagnostics remain locale-independent.

Supplier overloads defer message construction until the logger accepts the level:

```java
logger.fine(() -> "Rule count " + rules.size());
```

A supplier can still run even when every handler later rejects the record, because logger and handler gates are separate. Avoid expensive or side-effecting suppliers and configure the logger threshold appropriately.

String concatenation occurs before an ordinary logging call. Use parameters or suppliers when eager construction is material.

## LogRecord and Throwable Preservation

A `LogRecord` carries more than rendered text:

- Level.
- Logger name.
- Message pattern.
- Parameters.
- Optional resource bundle information.
- Timestamp and sequence information.
- Optional source class and method.
- Optional Throwable.

Preserve an exception with a Throwable-aware overload:

```java
logger.log(Level.WARNING, "Checkout failed for " + orderId, exception);
```

Logging only `exception.getMessage()` discards exception type, cause chain, stack trace, and suppressed exceptions from the record.

The deterministic formatter prints only the Throwable class for stable teaching output. A production formatter should retain enough context for diagnosis, commonly including the full stack trace.

Never log and silently ignore a failure unless the surrounding contract explicitly defines that recovery.

## Handlers and Formatters

`CollectingLogHandler.publish` follows the custom-handler contract:

```java
@Override
public void publish(LogRecord record) {
    if (isLoggable(record)) {
        messages.add(getFormatter().format(record));
    }
}
```

`isLoggable` applies the handler level and filter. The formatter then calls inherited `formatMessage(record)` to resolve JUL parameters.

`flush` writes buffered destination state when applicable. This in-memory handler has none. `close` releases resources; the demonstration clears its list.

File and socket handlers can fail during setup or publication. Configure them at application boundaries and define what happens if the diagnostic destination is unavailable.

A formatter should not mutate business state or recursively log through the same configuration.

## Configuration and Resource Bundles

JUL can be configured programmatically or through logging configuration properties managed by `LogManager`. System properties can point to a configuration file or configuration class.

Programmatic configuration is useful for the self-contained example. Larger applications often centralize startup configuration rather than letting each domain class create handlers.

Logger methods can associate resource bundles with message keys. Localization then happens when a formatter resolves the record. Keep stable machine-searchable event identity separate from translated prose when operations depend on aggregation.

Configuration behavior can be affected by launch settings and runtime environment. Tests that assert logs should install isolated handlers and restore or use unique logger names to avoid global-state leakage.

## Sensitive Data and Log Quality

Do not log passwords, secrets, access tokens, payment details, or unnecessary personal information. Parameterized logging does not make sensitive values safe.

Prefer identifiers and bounded context over entire object dumps. An order ID can correlate events without exposing a complete request.

Prevent log injection by controlling format and handling untrusted line breaks or delimiters according to the destination. Avoid allowing user input to become the message pattern when it should be a parameter.

Logs should be actionable, rate-aware, and consistent. High-volume success events at WARNING reduce signal; expected validation failures at SEVERE can create false incidents.

## Comparison Tables

### Annotation Mechanisms

| Mechanism | Question answered |
| --- | --- |
| `@Target` | Where may the annotation appear? |
| `@Retention` | How long does it survive? |
| `@Inherited` | Can class lookup see it through a superclass? |
| `@Repeatable` | Can the logical annotation occur multiple times? |
| `@Documented` | Should API documentation include its uses? |

### Built-In Contracts

| Annotation | Primary checker or consumer |
| --- | --- |
| `@Override` | Compiler verifies inherited method relationship. |
| `@FunctionalInterface` | Compiler verifies one abstract descriptor. |
| `@Deprecated` | Compiler/tools warn callers and expose migration status. |
| `@SuppressWarnings` | Compiler/tool suppresses selected warning categories. |
| `@SafeVarargs` | Compiler trusts author assertion about varargs-array safety. |

### Processing Phases

| Phase | API model | Can validate | Can generate | Can invoke application behavior |
| --- | --- | --- | --- | --- |
| JSR 269 compilation | `Element`, `TypeMirror`, `AnnotationMirror` | Yes, before class generation | Source, class, resources | No loaded application object is required or assumed. |
| Class-file tooling | Bytecode and attributes | Yes, after compilation | Indexes or transformed bytecode | Usually not application execution. |
| Runtime reflection | `Class`, `Method`, annotation proxies | Yes, after loading | In-memory models, proxies, runtime classes | Yes. |

### Processor Services

| Service | Use in a processor |
| --- | --- |
| `RoundEnvironment` | Find roots, annotated elements, final round, and prior errors. |
| `Elements` | Read declarations, packages, names, docs, and defaulted annotation values. |
| `Types` | Test type equality, subtyping, assignability, and erasure. |
| `Messager` | Attach notes, warnings, and errors to source. |
| `Filer` | Create managed generated artifacts. |

### Logging Components

| Component | Responsibility |
| --- | --- |
| Logger | Names source and performs first filtering gate. |
| LogRecord | Carries structured event data. |
| Handler | Filters and publishes to a destination. |
| Formatter | Converts an accepted record to destination text. |
| Filter | Applies custom acceptance logic. |
| LogManager | Manages global logger configuration. |

## Boundary and Failure Cases

### Wrong Annotation Target

Applying method-only `@BusinessRule` to a field fails at compile time.

### Missing Required Element

Using `@BusinessRule` without `value` fails because that element has no default.

### Illegal Element Type

Declaring `CheckoutRequest request();` as an annotation element fails because arbitrary domain objects are not legal element types.

### Runtime Lookup of CLASS Metadata

An annotation with CLASS retention can exist in the class file while ordinary runtime reflection returns no instance.

### Misread `@Inherited`

An annotation on an interface or method does not become inherited class metadata. The meta-annotation has narrow superclass semantics.

### Repeatable Lookup Mismatch

`getAnnotation` may not expand a repeated annotation container. Use `getAnnotationsByType` when repetition is part of the contract.

### Logger Accepted, Handler Rejected

A logger at ALL can create a FINE record that an INFO handler discards. Both gates matter.

### Duplicate Records

A child logger with its own handler can also publish to parent handlers. Disable parent propagation only when deliberate isolation is intended.

### Lost Exception Context

Logging only a message string drops the Throwable metadata. Pass the exception to an overload accepting it.

### Locale-Dependent Rendering

`MessageFormat` can localize Number and date parameters. Supply domain-stable text when logs require exact locale-independent representations.

### Recursive Logging

A handler, filter, or formatter that logs through the same path can recurse. Diagnostic infrastructure should avoid reentering itself.

### Global Logger State

Named loggers may outlive one test and retain handlers. Use unique names or restore configuration to prevent duplicate and order-dependent tests.

### Processor Not Compiled Yet

Putting processor source beside application source does not make it executable early enough in the same ordinary compilation. Compile or obtain the processor first, then place it on the processor path.

### Processor Not Discovered

A compiled processor does nothing unless selected with `-processor`, discovered as a service provider, or configured by the build tool. Annotation presence does not launch processors by itself.

### Unsupported or Unclaimed Annotation

A supported-type declaration that misses the annotation's canonical name prevents the intended processor from receiving it. Strict processing lint can reveal custom annotations that no processor claims.

### Duplicate Generated File

Calling `createSourceFile` twice for the same name in one compilation causes `FilerException`. Processors must understand rounds and generate each artifact once.

### Missing Default Values

`AnnotationMirror.getElementValues()` omits defaults. Use `Elements.getElementValuesWithDefaults` when a complete effective configuration is required.

### Repeatable Container Ignored

A processor that handles only the contained annotation mirror can miss repeated source syntax represented by the container. Test direct, repeated, and explicit-container forms.

### Runtime Retention Missing

A source processor can consume SOURCE retention, but a runtime registry cannot. If reflection drives behavior, RUNTIME metadata must survive class generation.

### Ambiguous Runtime Operation

Selecting the first reflective method is unstable and unsafe. Validate signatures and reject zero or multiple matches.

### Wrapped Business Failure

`Method.invoke` wraps a target exception in `InvocationTargetException`. A runtime framework must preserve or deliberately translate the cause.

## Exam-Level Combinations

For annotation questions, evaluate four layers separately:

1. Is the declaration syntax legal?
2. Does `@Target` permit this location?
3. Does retention preserve metadata for the proposed consumer?
4. Does the lookup method apply repetition or inheritance rules?

Consider:

```java
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Marker {}

@Marker class Parent {}
class Child extends Parent {}
```

`Child.class.getAnnotation(Marker.class)` can find Marker. `Child.class.getDeclaredAnnotation(Marker.class)` cannot because Child does not declare it.

For logging questions, trace the entire path:

```text
requested level
-> effective logger level
-> logger filter
-> local handlers
-> parent propagation
-> each handler level
-> each handler filter
-> formatter and destination
```

A message absent from output does not prove the logging method was never called.

Distinguish parameterized and Throwable overloads. `logger.log(level, pattern, object)` treats the object as a message parameter; `logger.log(level, message, throwable)` attaches exception context when the static argument type selects that overload.

For functional-interface questions, count effective abstract methods after excluding Object-equivalent methods and including inherited declarations. Do not count default or static methods.

For source processors, keep these types separate:

```text
source declaration -> Element
source type -> TypeMirror
source annotation -> AnnotationMirror
source annotation element value -> AnnotationValue
runtime declaration -> Class, Method, Field, Constructor
runtime annotation -> annotation proxy implementing its interface
```

For processing rounds, trace generated artifacts:

```text
round N roots + supported annotations
-> diagnostics
-> newly generated source/class files
-> round N+1 roots
-> final processingOver round
```

Returning true claims supported annotations; it does not indicate compilation success, runtime truth, or whether a file was generated.

For framework questions, locate the actual consumer. If an annotation appears to construct an object, identify the scanner or generated index, metadata model, constructor selection, invocation mechanism, registry, and failure policy behind that behavior.

## Practical Design Tradeoffs

Use annotations for stable metadata consumed across a clear boundary. Prefer ordinary methods and data when behavior is local and direct; annotations can hide control flow when overused.

Set the narrowest target and shortest retention that satisfy the consumer. Runtime retention increases availability, not correctness.

Make annotation defaults conservative and versionable. Adding a required element breaks existing uses; adding a defaulted element is usually easier to evolve.

Keep logging at application and service boundaries meaningful. Domain values should not depend on global logger configuration merely to exist.

Centralize production handler configuration. A domain service can request a named Logger, while startup decides destinations, formats, filters, and levels.

Preserve failures as Throwable records and continue the required control flow. Avoid duplicate logging at every layer; log where context and ownership are strongest.

Treat logs as production data: stable enough to search, minimal enough to protect users, and structured enough to support diagnosis without relying on locale-sensitive incidental formatting.

Move deterministic structural validation into source processing when early feedback justifies a compiler dependency. Keep environment-dependent choices such as credentials, active profiles, and live database availability at runtime.

Generate inspectable deterministic artifacts. Stable generated source is easier to test and debug than opaque runtime scanning, but aggregate indexes require careful incremental-build invalidation.

Keep annotation API, processor implementation, generated API, and runtime engine as distinct responsibilities. A tool may package them conveniently, but their lifecycle and dependency roles remain different.

Do not use reflection as an excuse to skip contracts. Runtime engines must validate duplicate components, missing constructors, ambiguous methods, unsupported field types, access restrictions, and wrapped failures explicitly.

## Quiz

1. Which retention policy is required for ordinary runtime reflection to read an annotation?

   - [ ] A. SOURCE
   - [ ] B. CLASS
   - [ ] C. RUNTIME
   - [ ] D. NATIVE

<details>
<summary>Show answer</summary>

C. RUNTIME preserves annotation metadata for reflective lookup.

[Read more](#retention-policies)

</details>

<br>

2. Which annotation element declaration is legal?

   - [ ] A. `Integer count();`
   - [ ] B. `String[] roles();`
   - [ ] C. `CheckoutRequest request();`
   - [ ] D. `String[][] matrix();`

<details>
<summary>Show answer</summary>

B. A one-dimensional array of a legal element type is permitted.

[Read more](#annotation-declaration-syntax)

</details>

<br>

3. Choose two. What does `@FunctionalInterface` permit?

   - [ ] A. One effective abstract method
   - [ ] B. Default methods
   - [ ] C. Two incompatible abstract methods
   - [ ] D. No abstract method

<details>
<summary>Show answer</summary>

A and B. Default methods do not add to the single abstract method requirement.

[Read more](#built-in-functionalinterface)

</details>

<br>

4. Why is `BusinessRuleProcessor` compiled before the application sources?

    - [ ] A. The compiler must load processor bytecode before it can execute the processor
    - [ ] B. Annotations cannot appear in source
    - [ ] C. Runtime reflection requires a database
    - [ ] D. JUL compiles processor classes

<details>
<summary>Show answer</summary>

A. Processor source is not executable; a later compilation loads its already compiled class.

[Read more](#why-the-processor-compiles-first)

</details>

<br>

5. What can cause another annotation-processing round?

    - [ ] A. A processor generates a new source or class file
    - [ ] B. A logger rejects FINE
    - [ ] C. Reflection calls `getMethods`
    - [ ] D. A formatter renders a record

<details>
<summary>Show answer</summary>

A. Newly generated declarations become roots for a later round.

[Read more](#processing-rounds)

</details>

<br>

6. Which compiler-model operation includes annotation defaults?

    - [ ] A. `AnnotationMirror.getElementValues()`
    - [ ] B. `Elements.getElementValuesWithDefaults(mirror)`
    - [ ] C. `Class.getDeclaredMethods()`
    - [ ] D. `Logger.getHandlers()`

<details>
<summary>Show answer</summary>

B. The Elements service combines explicit values with defaults from the annotation declaration.

[Read more](#annotationmirror-and-annotationvalue)

</details>

<br>

7. What is the result of `Messager` reporting `Diagnostic.Kind.ERROR`?

    - [ ] A. The compiler ignores it
    - [ ] B. The annotated method runs with a warning
    - [ ] C. Compilation fails
    - [ ] D. Runtime reflection removes the annotation

<details>
<summary>Show answer</summary>

C. An ERROR diagnostic makes the compilation unsuccessful.

[Read more](#validation-with-messager)

</details>

<br>

8. Why does the runtime framework unwrap `InvocationTargetException`?

    - [ ] A. To recover the original exception thrown by the invoked checkout method
    - [ ] B. To generate a source file
    - [ ] C. To change CLASS retention to RUNTIME
    - [ ] D. To discover annotation processors

<details>
<summary>Show answer</summary>

A. Reflection wraps a target failure; unwrapping preserves the business failure and its cause chain.

[Read more](#reflective-failure-semantics)

</details>

<br>

9. How should code preserve an exception's stack trace and cause in JUL?

   - [ ] A. Log only `exception.getMessage()`
   - [ ] B. Pass the Throwable to a logging overload
   - [ ] C. Convert the Throwable to a level
   - [ ] D. Add `@SuppressWarnings`

<details>
<summary>Show answer</summary>

B. The LogRecord then retains the Throwable and its complete diagnostic context.

[Read more](#logrecord-and-throwable-preservation)

</details>

<br>

10. A logger accepts FINE, but its only handler has level INFO. What happens to a FINE record?

    - [ ] A. The handler publishes it
    - [ ] B. The handler rejects it
    - [ ] C. Its level becomes INFO
    - [ ] D. JUL throws an exception

<details>
<summary>Show answer</summary>

B. Handler filtering is a separate gate after logger acceptance.

[Read more](#logger-and-handler-filtering)

</details>

## Debugging

For annotation failures, inspect declaration syntax, legal element values, target, retention, and the exact consumer. Use `javac -Xlint:all -Werror` for compiler contracts and `javap -v` to determine whether metadata entered the class file and whether it is runtime-visible.

For a processor that does not run, verify the processor was compiled first, then inspect processor path, explicit `-processor` selection or service registration, canonical supported annotation names, source version, and build-tool processing settings.

For wrong generated output, print round roots temporarily, inspect direct annotation mirrors, compare explicit values with values including defaults, flatten repeatable containers, and inspect the generated source under `-s`. Start every check from a clean build directory.

For duplicate-file errors, find every generation path and processing round. Generate each path once, avoid final-round generation, and pass accurate originating elements.

For unexpected runtime dispatch, print candidate classes and methods before invocation, validate complete signatures, reject ambiguity, and preserve `InvocationTargetException.getCause()`.

For repeated or inherited lookup errors, compare `getAnnotation`, `getDeclaredAnnotation`, `getAnnotationsByType`, and `getDeclaredAnnotationsByType`. Verify that inheritance is through a superclass and repetition uses a compatible container.

For missing logs, trace effective logger level, logger filter, handler attachment, parent propagation, each handler level, each handler filter, formatter, and destination. Do not add duplicate handlers before finding the failed gate.

For unstable log assertions, remove timestamps, thread assumptions, environment-specific logger names, and locale-sensitive Number or date rendering. Install an isolated handler and assert structured record facts before rendered text when practical.

For lost failure context, inspect `LogRecord.getThrown()`. Repair the logging overload rather than embedding only the exception message.

## Practice Lab

Build a small annotation-driven command system with both a JSR 269 processor and a runtime dispatcher, then add production-oriented event logging.

**Expected behavior:** source processing rejects malformed commands and generates a deterministic command index; runtime processing discovers and invokes valid commands; both models agree; logger output passes explicit logger and handler gates without duplicate or sensitive records.

**Requirements:**

1. Write exact expected output before changing code.
2. Declare runtime `@Command` and repeatable `@Permission` annotations with narrow targets and conservative defaults.
3. Compile `CommandProcessor` in a separate first stage.
4. Configure the second compilation with an explicit processor path and processor name.
5. Use `TypeElement`, `ExecutableElement`, `TypeMirror`, and semantic `Types` checks rather than parsing source text.
6. Read both explicit annotation values and declaration defaults.
7. Flatten direct and container forms of the repeatable annotation.
8. Reject private commands, wrong parameter types, duplicate names, and unsupported return types through element-attached ERROR diagnostics.
9. Include invalid fixtures proving every diagnostic path.
10. Generate a deterministic Java command index with accurate originating elements.
11. Prove that generation happens once across processing rounds.
12. Inspect generated source before running the application.
13. Add a runtime registry that builds the equivalent model through reflection.
14. Add a runtime dispatcher that rejects zero or multiple method matches.
15. Invoke one command and unwrap `InvocationTargetException` without losing its cause.
16. Compare generated and runtime indexes for equality.
17. Add a CLASS-retained annotation and prove with `javap -v` that reflection cannot read it.
18. Add a SOURCE-retained annotation and show that it does not enter the class file.
19. Compare declared and inherited class lookup, including the fact that method annotations are not inherited onto overrides.
20. Use `@Override`, `@FunctionalInterface`, `@Deprecated`, and one narrowly justified `@SuppressWarnings` use.
21. Configure one logger with parent handlers disabled and two handlers at different levels.
22. Add a filter that accepts records for one order ID without logging recursively.
23. Use one parameterized message and one deferred supplier message.
24. Log one invoked-command failure with its original Throwable, then propagate or translate by explicit policy.
25. Redact a simulated sensitive field before any diagnostic call.
26. Prevent locale-dependent numeric rendering in exact output.
27. Compile with strict Java 21 lint settings and run repeatedly from a clean build directory.
28. Delete generated output and prove the two-stage build recreates it.

**Transfer question:** Sketch the processing pipelines for a component-injection tool and a persistence mapper. For each one, identify annotation discovery, metadata validation, generated versus runtime model, object construction or SQL/JDBC action, caching, failure translation, logging, and shutdown ownership. State which checks can happen during compilation and which require runtime configuration.
