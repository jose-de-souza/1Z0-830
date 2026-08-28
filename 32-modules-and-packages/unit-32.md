[Index](../README.md)

# Modules and Packages

## Goal

Use packages to organize types and named modules to make dependencies, public APIs, reflection, and service providers explicit.

## Vocabulary and Purpose

A **package** is a namespace for related top-level types. It prevents every application from placing names such as `Product`, `Order`, and `Customer` in one global namespace. A package also forms an access boundary: a top-level type or member with no access modifier is package-private.

An **import** lets source code use an accessible type by its simple name. It does not copy code, add a dependency, or bypass access control. A **static import** does the same for accessible static members.

A **module** is a named set of packages and resources with a descriptor named `module-info.java`. The Java Platform Module System (JPMS) uses descriptors to answer four separate questions:

1. Which other modules must this module read?
2. Which packages are part of this module's public API?
3. Which packages permit deep reflection?
4. Which services does this module consume or provide?

This unit has two named modules:

| Module | Responsibility |
| --- | --- |
| `store.catalog` | Owns products, the catalog facade, and a product-labeling service provider. |
| `store.application` | Runs the storefront and consumes the catalog API and labeling service. |

The catalog exports API and service-contract packages. Its repository and provider implementation remain in a concealed package. This distinction is the central mental model: `public` controls access inside the Java language, while `exports` controls whether another named module can reach a public type's package.

## Run This Unit Independently

Open this directory. Compile both modules into an exploded-module directory:

```sh
javac --release 21 -Xlint:all -Werror -d out --module-source-path src -m store.catalog,store.application
```

Run the application by naming its module and main class:

```sh
java --module-path out --module store.application/ecommerce.application.StoreModuleApplication
```

Expected output:

```text
Application module: store.application
Catalog module: store.catalog
Products: [KB-21 - Keyboard, HD-5 - Drive]
Provider package exported: false
```

Inspect the resolved descriptors:

```sh
java --module-path out --describe-module store.catalog
java --module-path out --describe-module store.application
```

Remove `out` before recompiling from a clean state.

## Minimal Runnable Example

The source tree follows the module-source-path convention. Each immediate directory under `src` is a module:

```text
src/
|-- store.catalog/
|   |-- module-info.java
|   `-- ecommerce/catalog/
|       |-- api/
|       |-- internal/
|       `-- spi/
`-- store.application/
    |-- module-info.java
    `-- ecommerce/application/
```

The catalog descriptor declares its public packages and service provider:

```java
module store.catalog {
    exports ecommerce.catalog.api;
    exports ecommerce.catalog.spi;

    provides ecommerce.catalog.spi.ProductLabeler
            with ecommerce.catalog.internal.StandardProductLabeler;
}
```

The application descriptor declares a dependency and a service use:

```java
module store.application {
    requires store.catalog;

    uses ecommerce.catalog.spi.ProductLabeler;
}
```

The application can import `Catalog` and `ProductLabeler` because their packages are exported. It cannot import `CatalogRepository` or `StandardProductLabeler`, even though those classes are public, because `ecommerce.catalog.internal` is not exported.

## Reading the Example

Read the example from its boundaries inward.

1. Start with both `module-info.java` files. The application reads `store.catalog`; the catalog exports two packages and provides one service.
2. Open `Product` and `Catalog` in `ecommerce.catalog.api`. These public types form the catalog's ordinary client API.
3. Open `ProductLabeler` in `ecommerce.catalog.spi`. This exported interface is the service contract shared by consumer and provider.
4. Open `CatalogRepository` and `StandardProductLabeler` in `ecommerce.catalog.internal`. The catalog module can use its own concealed package, but the application cannot link directly to it.
5. Finish at `StoreModuleApplication`. It constructs the exported facade and asks `ServiceLoader` for a provider of the exported service contract.

Notice that the application never imports the provider implementation. The descriptor connects the consumer to the provider while preserving the implementation boundary.

## Step-by-Step Execution Trace

1. The launcher receives `--module-path out` and locates the exploded modules.
2. The root module is `store.application` because it appears before the slash in the `--module` argument.
3. Resolution follows `requires store.catalog`. Both application modules also read `java.base` implicitly.
4. The launcher loads `ecommerce.application.StoreModuleApplication` from `store.application`.
5. `new Catalog()` is legal because `store.application` reads `store.catalog`, `Catalog` is public, and `ecommerce.catalog.api` is exported.
6. `ServiceLoader.load(ProductLabeler.class)` is legal because the application descriptor contains `uses ecommerce.catalog.spi.ProductLabeler`.
7. The module system discovers the `provides` directive in `store.catalog` and creates `StandardProductLabeler` without requiring its package to be exported.
8. `Catalog.products()` delegates inside its own module to the concealed `CatalogRepository`.
9. The stream invokes the provider through the exported `ProductLabeler` interface and creates two labels.
10. `Module.isExported("ecommerce.catalog.internal")` returns `false`, confirming that public provider and repository classes are still concealed from ordinary clients.

## Package and Import Mechanics

A source file has at most one package declaration, and it must be the first non-comment statement. Imports follow it, then top-level type declarations:

```java
package ecommerce.catalog.api;

import java.util.List;
import static java.util.Comparator.comparing;

public final class Example {
}
```

The package name is part of a type's fully qualified name. `ecommerce.catalog.api.Product` and `ecommerce.shipping.api.Product` are different types even if their simple names match.

The compiler resolves an unqualified type name using declarations in the current compilation unit, the current package, explicit single-type imports, `java.lang`, and on-demand imports. An on-demand import such as `import java.util.*;` imports accessible types from exactly that package. It does not import `java.util.concurrent` or any other subpackage.

When two accessible types have the same simple name, qualify at least one use:

```java
java.util.Date utilityDate = new java.util.Date();
java.sql.Date databaseDate = java.sql.Date.valueOf("2025-05-01");
```

Static imports target static members of a type:

```java
import static java.lang.Math.PI;
import static java.lang.Math.min;
```

They do not import the declaring type, instance members, or package members. If two imported static methods create an ambiguous call, qualify the intended method with its type name.

Code in the unnamed package cannot be imported by code in a named package. A named module cannot contain an unnamed package, so modular applications use named packages throughout.

## Access and Module Boundaries

Language access and module accessibility are cumulative. For code in one named module to use a type in another named module, all applicable conditions must pass:

1. The consuming module reads the providing module.
2. The providing module exports the type's package to the consumer.
3. The top-level type is public.
4. The selected constructor, method, or field is accessible at the use site.

| Modifier | Same class | Same package | Subclass in another package | Unrelated class in another package |
| --- | --- | --- | --- | --- |
| `private` | Yes | No | No | No |
| package-private | Yes | Yes | No | No |
| `protected` | Yes | Yes | Yes, through inheritance rules | No |
| `public` | Yes | Yes | Yes | Yes, subject to module exports |

Cross-package `protected` access has an extra rule. A subclass may access the inherited member through itself or an expression whose type is that subclass (or its subclass), not through an arbitrary superclass instance.

An export exposes public and protected API elements according to normal Java access rules. It does not make private or package-private elements public. Conversely, a public type in a concealed package remains available to code inside its own module but not to ordinary code in other named modules.

## Module Descriptor Mechanics

The descriptor is compiled into `module-info.class`. It is a declaration, not a normal class, and uses a restricted set of directives.

| Directive | Meaning |
| --- | --- |
| `requires m` | This module reads module `m`. |
| `requires transitive m` | This module reads `m`, and modules reading this module also read `m`. |
| `requires static m` | Require `m` at compile time, but make it optional at run time. |
| `exports p` | Expose package `p` to every reading module. |
| `exports p to m1, m2` | Expose package `p` only to listed modules. |
| `opens p` | Permit deep reflection into package `p` for every module. |
| `opens p to m1, m2` | Permit deep reflection only to listed modules. |
| `uses s` | Declare that this module locates providers of service type `s`. |
| `provides s with impl` | Register `impl` as a provider of service type `s`. |

Every named module reads `java.base` without declaring it. Do not infer that it reads `java.sql`, `java.desktop`, or every other platform module.

`requires transitive` is appropriate when a dependency's types appear in the requiring module's public API. Suppose `store.checkout` exports a method returning a type from `store.catalog`. If its descriptor says `requires transitive store.catalog`, a module that requires `store.checkout` also reads `store.catalog`. Ordinary `requires` does not propagate readability.

`requires static` still requires the target when compiling. At run time the target may be absent, provided execution does not reach code that needs it. Both modifiers may be combined as `requires static transitive`.

A qualified export is an API for selected friend modules, not for every reader. Its target module names need not all be present when the exporting module is compiled, although the compiler may warn when targets are not found.

An `open module` declaration opens every package for deep reflection and cannot also contain individual `opens` directives. It does not export every package for ordinary source access. Opening and exporting solve different problems.

## Exports, Opens, and Services

Reflection separates ordinary access from deep reflective access:

| Declaration | Ordinary public access | Deep reflection into non-public members |
| --- | --- | --- |
| No directive | No | No |
| `exports p` | Yes | No |
| `opens p` | No | Yes |
| `exports p` and `opens p` | Yes | Yes |
| `open module m` | Only exported packages | Every package |

Public members of public types may be reflectively accessed under ordinary export rules. Deep reflection, such as suppressing access checks for a private field, requires an open package.

Services decouple a contract from implementations. The service type should be accessible to consumers, usually from an exported API or SPI package. A named consumer declares `uses`; a provider declares `provides ... with ...`. The provider implementation can stay concealed, as `StandardProductLabeler` does here.

`ServiceLoader` returns providers lazily. Do not assume ordering unless the application defines and enforces a policy. `findFirst()` is sufficient here because the module graph has one provider. A real application with multiple labelers might inspect metadata and choose explicitly.

## Class Path and Module Path

The class path and module path create different worlds:

| Deployment | Module identity | Readability and exports |
| --- | --- | --- |
| Class-path classes | One unnamed module per class loader | Reads every observable module; class-path packages are broadly exposed. |
| Explicit modular JAR or exploded module | Name from `module-info.class` | Descriptor rules are enforced. |
| Non-modular JAR on module path | Automatic module | Derived or declared automatic name; reads all modules in the graph and exports all its packages. |

A named module cannot declare `requires` on the unnamed module. This is why moving a legacy class-path dependency onto the module path as an automatic module can be a useful migration step.

Automatic module names can come from the JAR manifest's `Automatic-Module-Name` entry or be derived from the JAR filename. Filename-derived names are fragile because punctuation and version suffixes are transformed. A library can publish a stable manifest name before adding a full descriptor.

An automatic module is not the same as an explicit open module. Its migration-friendly behavior is broad, but it does not supply a carefully designed descriptor or stable package boundary.

## Tooling and Packaging

The JDK tools answer different questions:

| Tool | Typical modular use |
| --- | --- |
| `javac` | Compile module sources with `--module-source-path` and `-d`. |
| `java` | Resolve and run modules with `--module-path` and `--module`. |
| `jar` | Package a modular JAR and inspect its descriptor. |
| `jdeps` | Analyze class or module dependencies and suggest module requirements. |
| `jmod` | Create or inspect JMOD files used when assembling runtime images. |
| `jlink` | Build a custom runtime image from a resolved set of modules. |

Package an already compiled module with a main class:

```sh
jar --create --file store.application.jar --main-class ecommerce.application.StoreModuleApplication -C out/store.application .
```

Inspect it with `jar --describe-module --file store.application.jar`. A modular JAR has `module-info.class` at its root. The main class may be recorded in the descriptor by the packaging tool, but `main` is not a `module-info.java` directive.

`jdeps` reports dependencies that bytecode reveals. Reflection and dynamically selected service providers may require human review because static analysis cannot infer every runtime edge.

`jlink` works from named modules and their dependencies to produce a tailored runtime. JMOD files may contain native libraries and commands in addition to classes, and are intended for linking rather than ordinary application execution.

## Comparison Tables

### Package Versus Module

| Question | Package answers it | Module answers it |
| --- | --- | --- |
| What is the type's namespace? | Yes | No |
| Is a package-private member visible? | Yes | No |
| Which dependency is readable? | No | Yes |
| Is a public package exposed externally? | No | Yes |
| Is deep reflection permitted? | No | Yes |
| Is a service provider registered? | No | Yes |

### Common `requires` Forms

| Declaration in module `a` | `a` reads `b` | Readers of `a` read `b` | `b` required at run time |
| --- | --- | --- | --- |
| `requires b;` | Yes | No | Yes |
| `requires transitive b;` | Yes | Yes | Yes |
| `requires static b;` | Yes | No | No |
| `requires static transitive b;` | Yes | Yes at compile time | No |

### Import Versus Dependency

| Construct | Purpose |
| --- | --- |
| `import ecommerce.catalog.api.Product;` | Allows `Product` as a simple source name. |
| `requires store.catalog;` | Makes `store.catalog` readable to the consuming module. |
| `exports ecommerce.catalog.api;` | Makes that package accessible to readers. |

All three can matter at once. An import alone cannot repair a missing `requires` or missing `exports`.

## Boundary and Failure Cases

### Missing Readability

If `store.application` removes `requires store.catalog`, imports from catalog packages fail because the application module does not read the catalog module. Adding a class-path entry does not substitute for the descriptor relationship between these named modules.

### Concealed Package

If the application imports `ecommerce.catalog.internal.CatalogRepository`, compilation fails because `store.catalog` does not export that package. Making the class public is insufficient. Exporting the package would compile, but it would also turn an implementation package into supported external surface area.

### Missing Service Declaration

If a named consumer calls `ServiceLoader.load(ProductLabeler.class)` without declaring `uses ProductLabeler`, service loading fails with a `ServiceConfigurationError`. If no provider is resolved, `findFirst()` is empty and this example's `orElseThrow()` throws `NoSuchElementException`.

### Split Packages

Two resolved named modules cannot contribute the same package to one module graph. A package belongs to one named module. Split packages common in older class-path applications must be reorganized during modularization.

### Cycles

Module readability must not form a cycle. If `store.catalog` requires `store.application` while the application requires the catalog, compilation or resolution rejects the cyclic dependence. Move the shared contract to a lower-level module instead of forcing the cycle.

### Duplicate and Ambiguous Names

Two modules in the same configuration cannot have the same module name. Two accessible imported types with the same simple name make an unqualified use ambiguous. These are different failures: one concerns module identity; the other concerns source-name resolution.

### Resolution Versus Loading

A module may be present on the module path yet absent from the resolved graph. Root modules and `requires` edges determine resolution. Options such as `--add-modules` can add roots, but command-line repairs should not replace correct application descriptors.

## Exam-Level Combinations

Exam questions often combine three layers. Work from the outside inward:

1. **Resolution and readability:** Is each needed named module resolved, and does the consumer read it?
2. **Package exposure:** Is the package exported for ordinary access or opened for the requested reflection?
3. **Java access:** Is the type or member accessible under `public`, `protected`, package-private, or `private` rules?

Consider this descriptor:

```java
module store.checkout {
    requires transitive store.catalog;
    exports ecommerce.checkout.api;
    opens ecommerce.checkout.model to store.persistence;
}
```

A module requiring `store.checkout` also reads `store.catalog`, but it does not automatically gain access to concealed catalog packages. `store.persistence` gets deep reflective access to `ecommerce.checkout.model`, but ordinary clients cannot import that package merely because it is opened. Everyone reading `store.checkout` can use public types in `ecommerce.checkout.api`.

Now add services:

```java
module store.shipping {
    requires store.catalog;
    provides ecommerce.catalog.spi.ProductLabeler
            with ecommerce.shipping.FastLabeler;
}
```

The provider module must read the module containing the service interface. The consumer need not require every provider module directly; service binding can bring providers into the resolved graph. The consumer declares `uses`, and providers declare `provides`.

## Practical Design Tradeoffs

Modules work best when boundaries already reflect responsibilities. Use a small exported API rather than exporting implementation packages for convenience. A concealed implementation can change without creating source dependencies in consumers.

Do not create one module per class or package. A module should represent a cohesive deployable or architectural capability. Excessively fine modules add descriptors and dependency edges without improving ownership.

Use `requires transitive` only when clients genuinely need the dependency as part of your exported API. Applying it to every dependency leaks implementation choices and expands every client's readable graph.

Open only packages that a reflective framework needs. `open module` is convenient but broad. Qualified `opens` preserves a more precise boundary when the framework module name is known.

Services are useful when the consumer should depend on a contract and discover implementations at run time. Direct construction is simpler when there is one fixed implementation and no discovery requirement. JPMS does not make every factory or dependency-injection decision obsolete.

Automatic modules support staged migration, but explicit modules provide stable names and deliberate exports. Treat automatic behavior as a bridge rather than the finished API design.

## Quiz

1. `store.application` requires `store.catalog`, and `CatalogRepository` is public. Why can the application not import it?

   - [ ] A. Repositories cannot be public
   - [ ] B. Its package is not exported by `store.catalog`
   - [ ] C. The application must use a static import
   - [ ] D. `java.base` conceals it

<details>
<summary>Show answer</summary>

B. Readability is present, but the catalog does not export `ecommerce.catalog.internal`.

[Read more](#concealed-package)

</details>

<br>

2. Which declaration lets modules that require `store.checkout` also read `store.catalog`?

   - [ ] A. `requires static store.catalog;`
   - [ ] B. `exports store.catalog;`
   - [ ] C. `requires transitive store.catalog;`
   - [ ] D. `opens store.catalog;`

<details>
<summary>Show answer</summary>

C. Transitive readability propagates to modules that read `store.checkout`.

[Read more](#common-requires-forms)

</details>

<br>

3. Choose two. Which statements about `opens ecommerce.order.model;` are true?

   - [ ] A. It permits deep reflection into that package
   - [ ] B. It lets ordinary clients import every public type in that package
   - [ ] C. It differs from exporting the package
   - [ ] D. It makes private fields public

<details>
<summary>Show answer</summary>

A and C. Opening supports deep reflection; it neither exports the package for ordinary access nor changes Java access modifiers.

[Read more](#exports-opens-and-services)

</details>

<br>

4. What must a named module declare when it calls `ServiceLoader.load(ProductLabeler.class)`?

   - [ ] A. `exports ProductLabeler;`
   - [ ] B. `opens ProductLabeler;`
   - [ ] C. `uses ecommerce.catalog.spi.ProductLabeler;`
   - [ ] D. `provides ecommerce.catalog.spi.ProductLabeler;`

<details>
<summary>Show answer</summary>

C. A named service consumer declares `uses` for the service type.

[Read more](#exports-opens-and-services)

</details>

<br>

5. Which statement about the provider in this unit is correct?

   - [ ] A. Its implementation package must be exported to every consumer
   - [ ] B. Consumers must construct it directly
   - [ ] C. Its implementation may remain in a concealed package
   - [ ] D. Its module must be on the class path

<details>
<summary>Show answer</summary>

C. The `provides` directive registers the implementation without exporting its package to consumers.

[Read more](#exports-opens-and-services)

</details>

<br>

6. What does `requires static audit.api;` mean?

   - [ ] A. `audit.api` is optional at compile time and mandatory at run time
   - [ ] B. `audit.api` is mandatory at compile time and optional at run time
   - [ ] C. Every reader also reads `audit.api`
   - [ ] D. Only static members can be used

<details>
<summary>Show answer</summary>

B. A static requirement is checked during compilation but may be absent at run time if execution does not need it.

[Read more](#common-requires-forms)

</details>

<br>

7. Choose two. Which statements describe an automatic module?

   - [ ] A. It is a non-modular JAR placed on the module path
   - [ ] B. It exports all of its packages
   - [ ] C. It must contain `module-info.class`
   - [ ] D. It is identical to the unnamed module

<details>
<summary>Show answer</summary>

A and B. An automatic module has no explicit descriptor, receives a module name, and broadly exports its packages.

[Read more](#class-path-and-module-path)

</details>

<br>

8. Which import includes types from `java.util.concurrent`?

   - [ ] A. `import java.util.*;`
   - [ ] B. `import java.*;`
   - [ ] C. `import java.util.concurrent.*;`
   - [ ] D. `import static java.util.*;`

<details>
<summary>Show answer</summary>

C. An on-demand import includes accessible types in exactly the named package, not its subpackages.

[Read more](#package-and-import-mechanics)

</details>

<br>

9. A public package is exported, but the consuming named module has no readability edge to its module. What is missing?

   - [ ] A. An ordinary or transitive `requires` relationship
   - [ ] B. A static import
   - [ ] C. An `opens` directive
   - [ ] D. A package-private constructor

<details>
<summary>Show answer</summary>

A. Exporting controls exposure, while `requires` controls readability.

[Read more](#access-and-module-boundaries)

</details>

<br>

10. Which tool creates a custom runtime image from named modules and their dependencies?

   - [ ] A. `javap`
   - [ ] B. `jdeps`
   - [ ] C. `jlink`
   - [ ] D. `javadoc`

<details>
<summary>Show answer</summary>

C. `jlink` assembles a tailored runtime image from a resolved module graph.

[Read more](#tooling-and-packaging)

</details>

## Debugging

When modular code cannot compile or launch, diagnose one boundary at a time:

1. Confirm that the source path matches the declared package and that each package belongs to only one named module.
2. Confirm that the providing module is present on the module path and resolved from a root or dependency edge.
3. Check that the consumer reads the provider through `requires`, transitive readability, or service binding.
4. Check that the provider exports the package for ordinary access or opens it for the required reflection.
5. Apply normal type and member access rules only after module checks pass.
6. For services, verify matching `uses` and `provides ... with ...` declarations and ensure the provider is assignable to the service type.

Use `java --show-module-resolution` to see the resolved graph. Use `java --describe-module` or `jar --describe-module` to inspect what a descriptor actually says instead of relying on source assumptions. Use `jdeps` to find static dependencies when a required module is unclear.

For a controlled failure, add this import to `StoreModuleApplication`:

```java
import ecommerce.catalog.internal.CatalogRepository;
```

Compilation should report that `ecommerce.catalog.internal` is not visible because `store.catalog` does not export it. Remove the import rather than exporting the internal package; the existing `Catalog` facade is the supported boundary.

## Practice Lab

Extend the application with a third module named `store.reporting`.

**Expected behavior:** `store.reporting` consumes `ProductLabeler` with `ServiceLoader`, reads catalog products through exported APIs, and prints one report line without importing either class in `ecommerce.catalog.internal`.

**Requirements:**

1. Give `store.reporting` its own `module-info.java` and named package.
2. Declare the minimum `requires` and `uses` directives.
3. Keep `ecommerce.catalog.internal` concealed.
4. Compile all three modules with strict Java 21 lint settings.
5. Run the report from the module path and record the exact output.
6. Inspect `store.reporting` with `java --describe-module`.
7. Introduce one missing-`requires` failure and one concealed-package failure, then explain why each fails.

**Transfer question:** If reporting returns a public catalog type from an exported reporting API, decide whether `requires transitive store.catalog` is appropriate. Justify the decision from the client module's required readability, not from convenience.
