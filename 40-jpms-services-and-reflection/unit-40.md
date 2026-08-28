[Index](../README.md)

# JPMS Services and Runtime Reflection

## Goal

Build and explain a modular catalog application in which `ServiceLoader` discovers a concealed provider, annotations describe object mapping, reflection constructs immutable products and invokes derived operations, and a dynamic proxy intercepts repository calls.

By the end, reflection should no longer look like framework magic. You will be able to identify the metadata a framework reads, the members it selects, the access checks it crosses, the calls it makes, and the failures it translates.

## Vocabulary and Purpose

JPMS describes and enforces relationships among named modules. Reflection lets running code inspect and operate on types that may not have been known when framework code was compiled. The two meet at framework boundaries.

| Term | Meaning in this unit |
| --- | --- |
| module | A named set of packages with an explicit descriptor. |
| readability | Whether one named module reads another. |
| export | Permission for ordinary access to public package API. |
| open | Permission for deep reflection into a package. |
| service | An interface or abstract class used as a provider contract. |
| provider | An implementation registered with `provides ... with`. |
| consumer | A module declaring `uses` and loading providers. |
| reflection | Runtime inspection or use of types and members. |
| deep reflection | Reflective access that suppresses language access checks. |
| proxy | An object whose interface calls enter an invocation handler. |
| metadata model | A validated description built from reflective objects and reused by a framework. |

The example has three modules:

```text
catalog.app ----requires----> catalog.api <----requires---- catalog.provider
     |                              ^                             |
     +---------- uses CatalogSource + provides CatalogSource ----+
```

There is deliberately no `requires catalog.provider` in `catalog.app`. Service binding finds implementations around a shared API contract.

## Run This Unit Independently

Open a terminal in this unit's directory. These Java commands have the same form in PowerShell, Command Prompt, and POSIX-compatible shells:

```text
javac --release 21 -Xlint:all -Werror --module-source-path src -d mods -m catalog.api,catalog.provider,catalog.app
java --module-path mods -m catalog.app/catalog.app.Main
```

Expected output:

```text
Modules: provider=catalog.provider exported=false modelOpen=true
Service: memory-catalog rows=2
Plan: Product private-constructor [sku:String, title:String, priceCents:int, tags:List<String>]
Products: [KB-21@8900, MS-10@2500]
Derived: [KB-21|MECHANICAL KEYBOARD, MS-10|WIRELESS MOUSE]
Proxy: class=dynamic count=2 found=KB-21
Failure: Unknown SKU: MISSING
Calls: [findAll(), findAll(), count(), findBySku(KB-21), findBySku(MISSING)]
```

Inspect the resolved modules:

```text
java --module-path mods --describe-module catalog.api
java --module-path mods --describe-module catalog.provider
java --module-path mods --describe-module catalog.app
java --module-path mods --show-module-resolution -m catalog.app/catalog.app.Main
```

Directory removal is shell-specific.

PowerShell:

```powershell
Remove-Item -Recurse -Force mods
```

Command Prompt:

```bat
rmdir /s /q mods
```

POSIX-compatible shell:

```bash
rm -rf mods
```

## Minimal Runnable Example

The API module exports its service API, exports the model only to the application, and opens the model only to the application:

```java
module catalog.api {
    exports catalog.api;
    exports catalog.api.model to catalog.app;
    opens catalog.api.model to catalog.app;
}
```

The provider registers an implementation without exporting its implementation package:

```java
module catalog.provider {
    requires catalog.api;
    provides catalog.api.CatalogSource
            with catalog.provider.InMemoryCatalogSource;
}
```

The application depends only on the API:

```java
module catalog.app {
    requires catalog.api;
    uses catalog.api.CatalogSource;
}
```

The model carries runtime metadata. Its private constructor prevents callers from casually hydrating unvalidated rows:

```java
@CatalogEntity("products")
public final class Product {
    @CatalogConstructor
    private Product(
            @Column("sku") String sku,
            @Column("title") String title,
            @Column("priceCents") int priceCents,
            @Column("tags") List<String> tags) {
        // Assign validated immutable state.
    }
}
```

The mapper receives a class token because erased `T` cannot supply `T.class`:

```java
var mapper = new ReflectiveRowMapper<>(Product.class);
```

It finds the private selected constructor, validates it, crosses the permitted access boundary, and invokes it:

```java
List<Constructor<?>> candidates =
        Arrays.stream(entityType.getDeclaredConstructors())
                .filter(candidate -> candidate.isAnnotationPresent(
                        CatalogConstructor.class))
                .toList();

if (!constructor.trySetAccessible()) {
    throw new IllegalStateException("Package is not open to mapper");
}
return constructor.newInstance(arguments);
```

This is the framework loop:

1. Receive a discovery boundary such as a service contract or class token.
2. Inspect metadata.
3. Select members by explicit rules.
4. Validate a complete metadata model.
5. Cross only the required access boundary.
6. Invoke the selected operation.
7. Translate reflective failures.
8. Cache stable metadata when repeated work justifies it.

## Reading the Example

Read in dependency order, not file-system order.

1. Read the three descriptors and draw readability edges separately from service declarations.
2. Read `CatalogSource`, the only contract shared by provider and consumer.
3. Read `InMemoryCatalogSource`. Its package is concealed, yet service loading can instantiate it.
4. Read the model annotations and `Product`. Identify where each annotation may appear and how long it is retained.
5. Read `ReflectiveRowMapper`. Separate discovery, validation, access, binding, and invocation.
6. Read `DerivedValueReader`. Compare method invocation with constructor invocation.
7. Read `CatalogRepository`, its implementation, and `TracingProxy`.
8. Read `Main` last. It assembles policies owned by the other classes.

Ask four questions beside any reflective framework:

- What is its discovery boundary?
- What makes one candidate valid and another invalid?
- Which module owns the member, and is its package exported or open?
- What should the caller observe when invoked code fails?

## Step-by-Step Execution Trace

### 1. Module Resolution

The launcher starts with `catalog.app`. `requires catalog.api` makes the API readable. The application also declares `uses catalog.api.CatalogSource`.

Service binding examines observable modules and resolves `catalog.provider` because it provides the requested service. The graph includes all three modules although the application does not require the provider.

### 2. Service Discovery

`ServiceLoader.load(CatalogSource.class)` creates a lazy loader. `findFirst()` triggers provider lookup and instantiation.

The provider package is not exported. Service registration authorizes the service mechanism; it does not turn implementation classes into application API.

The provider uses a valid static provider method:

```java
private InMemoryCatalogSource() {
}

public static CatalogSource provider() {
    return new InMemoryCatalogSource();
}
```

Without such a method, the provider class itself must be assignable to the service and expose an appropriate public no-argument constructor.

### 3. Runtime Boundary Checks

`Main` asks runtime `Module` objects about two distinct permissions:

```java
providerModule.isExported(providerPackage, applicationModule); // false
modelModule.isOpen(modelPackage, applicationModule);           // true
```

The first result means application code cannot import provider types. The second permits `catalog.app` to perform deep reflection on model members. These methods report boundaries; they do not change them.

### 4. Mapper Metadata Construction

The mapper receives `Product.class`, verifies `@CatalogEntity`, finds declared constructors, filters for `@CatalogConstructor`, and requires exactly one match. It does not choose array element zero because reflection order is not framework policy.

`trySetAccessible()` succeeds once while the mapper builds its metadata because the model package is open to the application.

### 5. Parameter Binding

For every constructor `Parameter`, the mapper reads `@Column`, the raw class, and the generic type.

For `List<String> tags`:

```java
parameter.getType();              // interface java.util.List
parameter.getParameterizedType(); // java.util.List<java.lang.String>
```

The raw class supports runtime value checks. `ParameterizedType` describes the declaration. Erasure means the mapper must still inspect list elements if it needs runtime element validation.

### 6. Construction

Bindings extract values in parameter order. An `Integer` row value is valid for reflective unboxing to `int`. A numeric string is not parsed automatically.

`Constructor.newInstance(arguments)` invokes normal constructor code. Reflection bypasses source-level visibility only after access is permitted; it does not bypass invariants or defensive copies.

### 7. Derived Method Invocation

`DerivedValueReader` finds declared methods carrying `@DerivedValue`, sorts by annotation value for deterministic output, validates zero parameters and a `String` result, enables permitted access, and calls `Method.invoke`.

### 8. Proxy Creation

`Proxy.newProxyInstance` creates a runtime class implementing `CatalogRepository`. Every interface call reaches the handler with the proxy, a reflective `Method`, and an argument array or `null`.

The handler records the call and invokes the same method on the target.

### 9. Default Method and Self-Invocation

Calling `repository.count()` enters the handler. The handler delegates the default method to the target. Its internal `findAll()` call executes on `this`, the target, not on the proxy. That nested call is not intercepted.

This self-invocation boundary also matters to transaction, security, retry, and caching proxies.

### 10. Failure Unwrapping

The target's `findBySku("MISSING")` throws `NoSuchElementException`. `Method.invoke` wraps it in `InvocationTargetException`.

The handler throws `exception.getCause()`, so callers observe the business failure rather than reflection machinery.

## Module Descriptors and Readability

Every named module implicitly reads `java.base`. Other edges normally come from `requires`.

| Directive | Meaning |
| --- | --- |
| `requires m` | Read `m` at compilation and runtime. |
| `requires transitive m` | Read `m` and propagate readability to downstream readers. |
| `requires static m` | Require `m` while compiling when referenced; permit its absence at runtime. |

Readability is not accessibility. Reading a module does not expose every public type. The owner must export the type's package for ordinary access.

## Exports and Ordinary Access

An unqualified export exposes a package to all readers:

```java
exports catalog.api;
```

A qualified export names permitted readers:

```java
exports catalog.api.model to catalog.app;
```

Exports expose public API under ordinary Java access rules. They do not make private constructors callable, and they do not expose sibling packages.

## Opens and Deep Reflection

An open directive permits reflection to suppress language access checks in one package:

```java
opens catalog.api.model to catalog.app;
```

An unqualified `opens catalog.api.model` permits all modules. An `open module` opens every package and cannot also contain individual `opens` directives.

Prefer the narrowest intentional boundary:

1. Export only packages needed for ordinary API access.
2. Open only packages whose non-public members a runtime framework needs.
3. Qualify openings to known framework modules when practical.
4. Do not open provider implementations merely for service loading.

| Package state | Ordinary public access | Deep reflection |
| --- | --- | --- |
| exported, closed | Yes | Only where normal access permits. |
| concealed, open | No | Yes for permitted reflectors. |
| exported, open | Yes | Yes. |
| concealed, closed | No | No. |

## Services as a Discovery Boundary

Reflection does not scan the universe of classes. JPMS services provide deliberate discovery.

The service type belongs in an API module. Consumers require that API and declare `uses`. Providers require the API and declare `provides`.

`ServiceLoader` is lazy. Discovery or instantiation may throw `ServiceConfigurationError`. A robust application decides whether zero, one, or multiple providers are valid.

Do not treat `findFirst()` as business priority. Provider order is not a portable selection contract. Select by explicit provider metadata and reject duplicates.

`ServiceLoader.Provider<S>` separates type inspection from instantiation:

```java
List<ServiceLoader.Provider<CatalogSource>> providers =
        loader.stream().toList();
Class<? extends CatalogSource> type = providers.getFirst().type();
CatalogSource source = providers.getFirst().get();
```

## Class Objects

`Class<T>` represents a runtime class, interface, array, primitive, `void`, record, annotation type, or enum.

```java
Class<Product> literal = Product.class;
Class<?> runtime = product.getClass();
Class<?> loaded = Class.forName("catalog.api.model.Product");
Class<?> primitive = int.class;
Class<?> array = String[].class;
```

A class literal is statically typed and does not initialize the class. `getClass()` reveals the actual runtime type and cannot be called on `null`. `Class.forName(String)` normally initializes the named class.

Load without initialization and choose a loader with:

```java
Class<?> type = Class.forName(
        "catalog.api.model.Product", false, Product.class.getClassLoader());
```

Class identity combines binary name and defining class loader. Equal names loaded by different loaders produce different runtime types.

Useful questions include `isInterface()`, `isAnnotation()`, `isEnum()`, `isRecord()`, `isArray()`, `isPrimitive()`, `isSealed()`, and `isSynthetic()`.

Read assignability right to left:

```java
CatalogSource.class.isAssignableFrom(providerType)
```

asks whether a provider value can be assigned to a `CatalogSource` variable.

## Public and Declared Members

| API | Visibility | Inheritance |
| --- | --- | --- |
| `getMethods()` | Public methods | Includes inherited public methods. |
| `getDeclaredMethods()` | All methods declared directly | Excludes inherited methods. |
| `getFields()` | Public fields | Includes inherited public fields. |
| `getDeclaredFields()` | All fields declared directly | Excludes inherited fields. |
| `getConstructors()` | Public constructors | Constructors are never inherited. |
| `getDeclaredConstructors()` | All declared constructors | Constructors are never inherited. |

Singular lookups require exact parameter classes and throw checked lookup exceptions:

```java
type.getMethod("findBySku", String.class);
type.getDeclaredMethod("searchLabel");
type.getDeclaredConstructor(String.class, String.class, int.class, List.class);
```

Do not choose candidates by array index. Filter by semantic rules, sort only for presentation, and reject ambiguity.

## Member Metadata

`Field`, `Method`, and `Constructor` implement `Member`; executable members share `Executable`.

```java
boolean isPublic = Modifier.isPublic(method.getModifiers());
boolean isStatic = Modifier.isStatic(method.getModifiers());
```

Methods expose declaring class, raw and generic parameter types, raw and generic return types, declared exceptions, and flags such as `isDefault()`, `isBridge()`, `isSynthetic()`, and `isVarArgs()`.

Compilers may generate bridge and synthetic methods. A scanner must decide whether to ignore them, or one source method may appear in extra runtime forms.

## Parameters and Names

`Executable.getParameters()` returns `Parameter` metadata. Types and annotations remain useful, but source names are not guaranteed.

Without `javac -parameters`, names may appear as `arg0`. Check `isNamePresent()` before using `getName()` as a contract.

This unit uses explicit `@Column("sku")` metadata, so mapping does not depend on compiler-retained names.

## Runtime Annotations

Reflection sees an annotation only with `RetentionPolicy.RUNTIME`:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.CONSTRUCTOR)
public @interface CatalogConstructor {
}
```

Core operations are `isAnnotationPresent`, `getAnnotation`, `getDeclaredAnnotations`, and `getAnnotationsByType`. The last one flattens repeatable annotations.

Runtime reflection works with loaded classes and annotation proxy objects. Unit 39's processor worked during compilation with `Element`, `TypeMirror`, and `AnnotationMirror`. These are different models and phases.

## Generic Types at Runtime

Java erases most generic arguments from object identity:

```java
List.of("x").getClass() == List.of(1).getClass(); // true
```

Declarations can retain generic signatures through `Type`:

| Representation | Example |
| --- | --- |
| `Class<?>` | `String`, raw `List`, `int`, `String[]` |
| `ParameterizedType` | `List<String>` |
| `TypeVariable<?>` | `T` in `Box<T>` |
| `WildcardType` | `? extends Product` |
| `GenericArrayType` | `T[]` |

For `List<String>`, `getType()` returns raw `List.class`; `getParameterizedType()` returns a `ParameterizedType` whose argument is `String.class`.

Signature metadata describes a declaration. Heap pollution can still put an integer in a purported `List<String>`, so the mapper checks actual elements too.

A `Class<T>` token preserves a raw entity type. Capturing a complete type such as `List<Product>` requires a richer token preserving `Type`; `List.class` cannot carry its element argument.

## Reflective Construction

`Constructor<T>.newInstance` is the modern API. `Class.newInstance()` is deprecated because it loses constructor selection and has poor exception behavior.

A safe pipeline validates before invocation:

1. Require the type annotation.
2. Find all candidate constructors.
3. Require exactly one selection.
4. Validate every parameter annotation and supported type.
5. Verify deep access once.
6. Extract all arguments.
7. Invoke and translate failures.

| Failure | Meaning |
| --- | --- |
| `InstantiationException` | The declaring type cannot be instantiated. |
| `IllegalAccessException` | Access is not permitted. |
| `IllegalArgumentException` | Arguments have wrong count or incompatible types. |
| `InvocationTargetException` | Constructor code itself threw. |
| `ExceptionInInitializerError` | Class initialization failed. |

Reflection performs invocation conversions such as unboxing `Integer` for `int`. It does not parse `"8900"` into an integer; mapping policy must define conversions.

## Reflective Method Invocation

`Method.invoke(receiver, arguments...)` invokes an instance method. For static methods, the receiver is ignored and conventionally `null`.

The result is `Object`: primitive results are boxed and `void` returns `null`.

Validate receiver compatibility, static policy, parameters, result type, visibility, module access, and annotation ambiguity before invocation.

Separate machinery failures from target failures:

```java
try {
    return method.invoke(target, arguments);
} catch (InvocationTargetException exception) {
    throw exception.getCause();
}
```

Preserve causes and distinguish invalid framework configuration from business-code failure.

## Fields, Records, and Sealed Types

Reflection can read and write fields, but access is not design permission. Writing private or final state can violate invariants and publication assumptions. Prefer constructors or public behavior.

Records expose `RecordComponent` metadata: name, raw and generic type, annotations, and accessor. Components are not fields, although a compiler normally creates corresponding private final fields.

```java
if (type.isRecord()) {
    for (RecordComponent component : type.getRecordComponents()) {
        Method accessor = component.getAccessor();
    }
}
```

For sealed types, `getPermittedSubclasses()` reveals permitted direct subtypes. For enums, `getEnumConstants()` returns declaration-order constants. A framework still needs policy for those shapes.

## AccessibleObject and JPMS Checks

Constructors, methods, and fields extend `AccessibleObject`.

`canAccess(receiver)` asks whether access currently succeeds. `trySetAccessible()` attempts suppression and returns `false` when denied. `setAccessible(true)` throws when suppression is denied.

None overrides JPMS encapsulation. Deep access in named modules generally requires the declaring package to be open to the caller's module.

`--add-opens` can amend a launch for diagnostics or migration:

```text
java --add-opens catalog.api/catalog.api.model=catalog.app --module-path mods -m catalog.app/catalog.app.Main
```

Do not use it to conceal a missing intentional production contract.

## Dynamic Proxies

JDK proxies implement interfaces; they do not subclass arbitrary concrete classes.

```java
Object proxy = Proxy.newProxyInstance(
        CatalogRepository.class.getClassLoader(),
        new Class<?>[] {CatalogRepository.class},
        handler);
```

Uses include metrics, authorization, retry, transactions, lazy clients, and logging. A handler must deliberately address inherited methods, default methods, `equals`, `hashCode`, and `toString`.

Only calls made through the proxy are intercepted. Calls by a target on `this` stay on the target.

If a handler throws a checked exception not declared by the interface, proxy dispatch wraps it in `UndeclaredThrowableException`. Runtime exceptions and errors can pass through.

## Reflection Is Mechanism, Framework Code Is Policy

Reflection can enumerate constructors; it cannot decide which is injectable. It can read annotations; it cannot decide whether missing metadata is an error. It can invoke methods; it cannot choose retry or translation rules.

This mapper's policy is explicit:

```text
type must have @CatalogEntity
exactly one constructor must have @CatalogConstructor
every parameter must have @Column
supported values are String, int, and List<String>
the package must be open
bad row values fail before construction
target runtime failures remain target runtime failures
```

Good errors name the type, member, annotation, or column that violated policy.

## Metadata Validation and Caching

Build an immutable metadata model once per application type and reuse it. A production framework can use `ClassValue`:

```java
private static final ClassValue<EntityModel> MODELS =
        new ClassValue<>() {
            @Override
            protected EntityModel computeValue(Class<?> type) {
                return inspectAndValidate(type);
            }
        };
```

`ClassValue` cooperates with class unloading. A global map with strong `Class` keys can retain plug-in class loaders.

Validate eagerly when building metadata. Cache stable type facts, not row values or request data.

## Reflection, Method Handles, and Generation

| Technique | Strength | Constraint |
| --- | --- | --- |
| Core reflection | Direct, readable metadata API. | Dynamic checks and wrapper-based invocation. |
| Method handles | Typed, composable invocation machinery. | Steeper lookup and adaptation model. |
| Dynamic proxy | Reusable interface interception. | Interface boundary and proxy semantics. |
| Generated code | Specialized direct calls. | Build/runtime complexity. |

Start with correctness. Cache metadata, benchmark real work, and change mechanisms only with evidence. Many frameworks combine Unit 39's build-time indexing with this unit's runtime interpretation.

## Automatic and Unnamed Modules

Class-path code belongs to the unnamed module. A non-modular JAR on the module path becomes an automatic module.

Automatic modules read every resolved module and export all packages. Their names come from `Automatic-Module-Name` or the filename. Filename-derived names are fragile.

They ease migration but weaken boundaries. Named modules cannot require the unnamed module by name. Split packages are prohibited among named modules in one configuration.

Unit 41 handles packaging, dependency analysis, runtime images, and migration workflows. This unit keeps focus on runtime access and behavior.

## Comparison Tables

### Module Directives

| Directive | Owner | Purpose |
| --- | --- | --- |
| `requires` | Reader | Adds readability. |
| `exports` | Package owner | Allows ordinary public API access. |
| `opens` | Package owner | Allows deep reflection. |
| `uses` | Consumer | Declares service consumption. |
| `provides ... with` | Provider | Registers an implementation. |

### Reflection Questions

| Question | API |
| --- | --- |
| Actual runtime class? | `value.getClass()` |
| All inherited public methods? | `getMethods()` |
| Directly declared methods of any visibility? | `getDeclaredMethods()` |
| Raw parameter type? | `getType()` |
| Generic declared parameter type? | `getParameterizedType()` |
| Runtime annotation present? | `isAnnotationPresent(...)` |
| Deep access permitted? | `trySetAccessible()` |
| Invoked code threw? | Cause of `InvocationTargetException` |

### Discovery Mechanisms

| Mechanism | Boundary |
| --- | --- |
| Class literal | One statically known type. |
| `Class.forName` | One binary name and loader. |
| `ServiceLoader` | Registered providers. |
| Member enumeration | One known declaring type. |
| Resource/index scanning | An external search policy. |

Core reflection has no universal operation to find every class carrying an annotation. Frameworks need explicit resources, indexes, module traversal, or service declarations.

## Boundary and Failure Cases

### Provider Not Observable

The provider module is absent from the module path. No provider is found despite valid source declarations.

### Missing `uses`

A named consumer loads a service without declaring consumption. Service loading rejects the missing descriptor contract.

### Invalid Provider

The implementation fails provider-method or constructor rules. Compilation or instantiation rejects it.

### Assuming Provider Order

Multiple providers exist and `findFirst()` silently chooses one. Select explicitly and reject duplicate keys.

### Readable but Not Exported

The application reads the module but cannot compile against a type in a concealed package.

### Open but Not Exported

Permitted deep reflection may work, but ordinary imports are not granted.

### Exported but Not Open

Public model API works, while deep private-constructor access fails.

### Wrong Member Family

`getConstructors()` misses a private constructor; `getDeclaredConstructors()` was required.

### Reflection Order

Code selects array element zero. Runtime or compiler changes alter behavior because enumeration order is not a semantic contract.

### Ambiguous Metadata

Two constructors carry the selecting annotation. Reject them rather than choosing accidentally.

### Annotation Not Retained

`SOURCE` or `CLASS` metadata is invisible to runtime annotation lookup.

### Missing Parameter Names

Code relies on `getName()` without `-parameters` and sees `arg0`. Explicit mapping metadata avoids that dependency.

### Raw Type Mistaken for Generic Type

`getType()` returns only `List.class`; it does not reveal `String`.

### Signature Mistaken for Runtime Proof

`List<String>` metadata does not prevent heap pollution. Validate actual elements when necessary.

### Null for a Primitive

Reflective invocation cannot unbox null to `int`. Validate and name the column first.

### Unsupported Conversion

Reflection does not parse a numeric string. Conversion belongs to mapper policy.

### Wrapped Target Failure

The framework leaks `InvocationTargetException`, coupling callers to machinery.

### Proxy Self-Invocation

A target method calls another operation on `this`; the nested call bypasses interception.

### Proxy Object Methods

Calling `toString()` enters the handler and may recurse or pollute call logs unless handled deliberately.

### Class-Loader Leak

A static map strongly retains classes from unloaded plug-ins. Use lifecycle-aware caching.

### Final-State Mutation

Reflective field writes bypass constructor invariants even when access technically succeeds.

## Exam-Level Combinations

### Requires Is Not Exports

`requires catalog.api` makes the API readable. It does not expose concealed packages.

### Opens Is Not Exports

Opening permits deep reflection by named targets. It does not permit ordinary source imports.

### Qualified Boundaries

Qualified `exports` and `opens` grant rights only to named target modules, not every reader.

### Service Direction

Consumer and provider both depend on the API. The consumer does not require or import the provider.

### Public Provider, Concealed Package

A provider class may be public while its package remains unexported. `public` and module exposure are separate checks.

### Declared Versus Inherited

`getDeclaredMethods()` finds private direct methods but omits inherited methods. `getMethods()` includes inherited public methods but omits private methods. Supporting inherited metadata may require a superclass walk.

### Erasure and Class Tokens

`T.class` is illegal. Passing `Product.class` reifies the raw entity type, not arbitrary nested generic arguments.

### Invocation Conversion

`Integer` can unbox to `int`. `Long` is not accepted merely because it is numeric, and `String` is not parsed.

### Target Failure

Invocation wrappers distinguish machinery failure from exceptions thrown by invoked code. Inspect the cause.

### Proxy Default Method

A default method called through a proxy reaches the handler. Calls made on the delegated target do not re-enter the proxy.

## Practical Design Tradeoffs

### Explicit Wiring or Discovery

Direct construction is easiest to navigate. `ServiceLoader` earns its complexity when implementations are genuine extension points.

### Public Construction or Deep Reflection

A public factory is a stronger source contract. Deep reflection supports framework hydration of immutable models but couples private shape to framework policy.

### Annotations or Conventions

Annotations make intent explicit but create contracts to validate and version. Conventions reduce declarations but can match unexpectedly.

### Runtime Interpretation or Generation

Reflection supports dynamic providers. Compile-time generation catches more errors early and can emit direct calls. Hybrid systems use both.

### Proxy or Decorator

A proxy applies one handler to many interfaces. A hand-written decorator is statically visible and easier to debug. JDK proxies cannot intercept non-interface calls.

### Broad or Qualified Opens

Broad openings simplify unknown integration. Qualified openings reduce access but couple the model descriptor to a framework module name.

### Eager or Lazy Validation

Eager metadata validation makes failures deterministic at startup. Lazy validation saves unused work but moves failure into requests.

## Quiz

1. A package is open but not exported to an application. Which is correct?

   - [ ] A. `opens` implies ordinary imports.
   - [ ] B. Permitted deep reflection may work, but ordinary imports are not granted.
   - [ ] C. Neither access form can work.
   - [ ] D. The package joins `java.base`.

<details>
<summary>Show answer</summary>

B. `opens` controls deep reflection, not ordinary compiled access.

[Read more](#opens-and-deep-reflection)

</details>

<br>

2. Which operation finds `Product`'s private constructor?

   - [ ] A. `getConstructors()`
   - [ ] B. `getDeclaredConstructors()`
   - [ ] C. `getMethods()`
   - [ ] D. `getRecordComponents()`

<details>
<summary>Show answer</summary>

B. Declared constructors include private constructors; public constructors do not.

[Read more](#public-and-declared-members)

</details>

<br>

3. Choose two. What must the modular consumer do?

   - [ ] A. Require the service API module.
   - [ ] B. Declare `uses` for the service.
   - [ ] C. Export the provider package.
   - [ ] D. Require every provider directly.

<details>
<summary>Show answer</summary>

A and B. The consumer reads the shared API and declares service consumption.

[Read more](#services-as-a-discovery-boundary)

</details>

<br>

4. For `List<String> tags`, what do the raw and generic parameter APIs return?

   - [ ] A. `String.class` and `List.class`
   - [ ] B. Both return a list instance.
   - [ ] C. `List.class` and a `ParameterizedType` describing `List<String>`.
   - [ ] D. Both return `String.class`.

<details>
<summary>Show answer</summary>

C. `getType()` gives the raw class; `getParameterizedType()` preserves declaration metadata.

[Read more](#generic-types-at-runtime)

</details>

<br>

5. Why does the mapper receive `Product.class`?

   - [ ] A. Erased `T` cannot be written as `T.class`.
   - [ ] B. Reflection works only on final classes.
   - [ ] C. Class literals initialize all fields.
   - [ ] D. JPMS forbids generic constructors.

<details>
<summary>Show answer</summary>

A. The class token supplies the raw runtime type erased `T` cannot provide itself.

[Read more](#reflective-construction)

</details>

<br>

6. Invoked code throws `NoSuchElementException`. What does `Method.invoke` throw directly?

   - [ ] A. `NoSuchMethodException`
   - [ ] B. `InvocationTargetException` with the target exception as cause
   - [ ] C. `ClassNotFoundException`
   - [ ] D. Nothing

<details>
<summary>Show answer</summary>

B. The wrapper separates target failure from lookup and access machinery.

[Read more](#reflective-method-invocation)

</details>

<br>

7. What happens when JPMS denies `trySetAccessible()`?

   - [ ] A. It permanently exports the package.
   - [ ] B. It returns `false`.
   - [ ] C. It changes the member to public.
   - [ ] D. It moves the caller to the unnamed module.

<details>
<summary>Show answer</summary>

B. The method cannot override module encapsulation and reports failure.

[Read more](#accessibleobject-and-jpms-checks)

</details>

<br>

8. `count()` is intercepted and delegated; its body calls `findAll()` on the target. How many handler entries does that complete call make?

   - [ ] A. Zero
   - [ ] B. One
   - [ ] C. Two
   - [ ] D. Default methods cannot be proxied.

<details>
<summary>Show answer</summary>

B. `count()` crosses the proxy; self-invocation on the target does not.

[Read more](#dynamic-proxies)

</details>

<br>

9. Why reject two annotated constructors instead of choosing the first?

   - [ ] A. Constructor enumeration order is not a semantic selection contract.
   - [ ] B. Annotations cannot appear on overloaded constructors.
   - [ ] C. Java requires one constructor.
   - [ ] D. Reflection sorts constructors by name.

<details>
<summary>Show answer</summary>

A. Framework policy must reject ambiguity rather than depend on unspecified order.

[Read more](#reflection-is-mechanism-framework-code-is-policy)

</details>

<br>

10. Choose two. Which `ServiceLoader` claims are correct here?

   - [ ] A. The provider package can remain unexported.
   - [ ] B. Discovery is lazy as the loader is queried.
   - [ ] C. `findFirst()` defines business priority.
   - [ ] D. The consumer imports the implementation.

<details>
<summary>Show answer</summary>

A and B. Service registration preserves implementation concealment, and loading is lazy.

[Read more](#services-as-a-discovery-boundary)

</details>

## Debugging

Identify the failing phase before changing access flags.

1. **Compilation:** For inaccessible imported types, inspect readability and `exports`. `opens` does not fix imports.
2. **Resolution:** Use `--describe-module` and `--show-module-resolution`. Confirm matching `uses` and `provides` service types.
3. **Discovery:** Distinguish zero providers, invalid configuration, and ambiguity.
4. **Metadata:** Inspect signatures, runtime retention, target locations, declared-versus-public lookup, inheritance, bridge methods, and synthetic members.
5. **Access:** Report declaring module, caller module, and package. Use `trySetAccessible()` rather than assuming access.
6. **Binding:** Report column, expected raw/generic type, actual class, and null status before invocation.
7. **Invocation:** Separate access and argument failures from `InvocationTargetException`; preserve the target cause.
8. **Proxying:** Verify the caller holds the proxy, then check self-invocation and object/default methods.
9. **Caching:** Inspect static caches for retained classes or stale metadata after redeployment.

As a negative experiment, temporarily remove:

```java
opens catalog.api.model to catalog.app;
```

Recompile and run. Ordinary model imports still compile because the package remains exported to the application, but private-constructor access fails at runtime. Restore the directive afterward.

Do not make the API an `open module` as a first response. That broadens every package and hides the actual contract.

## Practice Lab

Extend the framework without adding a direct application dependency on the provider.

1. Add a second provider in a fourth module. Select by explicit key and reject unknown or duplicate keys.
2. Add `long stock` to `Product`. Extend primitive-wrapper validation and make invalid-row diagnostics identify column, expected type, and actual type.
3. Add a second `@DerivedValue` method. Prove output order comes from explicit sorting, not reflection order.
4. Add an inherited derived method. Decide whether inherited metadata is supported, then implement that policy explicitly.
5. Define proxy behavior for `equals`, `hashCode`, and `toString` without recursive logging.
6. Add an invalid entity with two selected constructors and fail before processing rows.
7. Supply a polluted tag list containing an integer. Show that declaration inspection passes while element validation fails.
8. Remove qualified `opens`, observe runtime failure, and restore it. Remove qualified `exports`, observe compile-time failure, and restore it. Explain the phase difference.

Finish with two diagrams: the resolved module graph and the proxy-to-target runtime call path. Label each arrow as readability, ordinary access, deep reflection, service binding, or delegation.