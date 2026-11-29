[Index](../README.md) | Previous: [37 Executors and Synchronization](../37-executors-and-synchronization/unit-37.md) | Next: [39 JPMS Services and Runtime Reflection](../39-jpms-services-and-reflection/unit-39.md)

# Modules and Packages

| | |
| --- | --- |
| Exam objective | Packaging and Deploying Java Code: define modules and expose module content, including that by reflection, and declare module dependencies; define services, providers, and consumers; compile Java code. Services in depth follow in Unit 39, JAR files and migration in Unit 40. |
| Prerequisites | [Unit 12](../12-access-control-and-encapsulation/unit-12.md) (packages, `public` and package access) and [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can read a `module-info.java` file and say what each line allows and forbids. For any class in one module and any use of it in another, you can say whether the code compiles and why. You can tell `exports` from `opens`, and say which of them the compiler cares about and which matters only to reflection when the program runs. You can follow a `requires transitive` chain. You can compile several modules and start a class in one of them from the command line. And you can say what `uses` and `provides` declare.

## First Mental Model

Unit 12 gave a class two choices: `public`, visible to all the world, or not public, visible in its own package. For a large program that is too coarse. A library has packages that are its interface and packages that are its inner workings, and the classes of the inner workings must be `public` so that the library's own packages can use each other. Then every other program can use them too.

A module adds a wall around a group of packages. The module's descriptor, a file named `module-info.java`, states two things:

- **What the module needs:** which other modules it reads. `requires`.
- **What the module offers:** which of its packages others may use. `exports`.

Everything not exported stays inside, however `public` its classes are. So for code in one module to use a class in another, three things must all hold: the using module `requires` the other; the other `exports` the package of the class; and the class is `public`, as before.

The compiler checks this, and so does the JVM when the program starts and runs. A missing module is found at start-up, before `main` begins.

The JDK itself is divided into modules. `java.base` holds `java.lang`, `java.util`, `java.io` and the like, and every module reads it without saying so.

## Vocabulary

| Term | Meaning |
| --- | --- |
| module | A named set of packages with a descriptor. |
| module descriptor | The file `module-info.java` in the root folder of a module; compiled to `module-info.class`. |
| to read | Module A reads module B if A `requires` B, directly or through a transitive requirement. |
| to export | To make the public types of a package usable by other modules. |
| to open | To make all types and members of a package reachable by reflection at run time. |
| qualified | Said of an `exports` or `opens` with `to`: for the named modules only. |
| implied readability | What `requires transitive` gives: whoever reads this module also reads that one. |
| module path | The list of places where the tools look for modules; the option `--module-path` or `-p`. |
| service | An interface or abstract class for which modules can supply implementations without being named. |
| provider, consumer | The module that `provides` an implementation; the module that `uses` the service. |
| `java.base` | The module of the core packages; required implicitly by every module. |

## Run This Unit

Open a terminal in this folder. The main example has two modules under `src`: `store.catalog` exports an API package and a service package and keeps a third package to itself, and `store.application` uses it.

```sh
javac --release 21 -Xlint:all -Werror -d out --module-source-path src -m store.catalog,store.application
java --module-path out --module store.application/ecommerce.application.StoreModuleApplication
```

Expected output:

```text
Application module: store.application
Catalog module: store.catalog
Products: [KB-21 - Keyboard, HD-5 - Drive]
Provider package exported: false
```

The [Worked Trace](#worked-trace) follows the four lines. The smaller examples of this unit are under `rules`, one folder for each, with one subfolder per module.

## Module Descriptor Mechanics

**Rule: a module is declared in a file `module-info.java` in the module's root folder; `requires` names a module this one reads, and `exports` names a package of this one that others may use.**

The example `rules/basics` has two modules. On disk:

```text
rules/basics/
├── shop.stock/
│   ├── module-info.java
│   └── shop/stock/
│       ├── api/Stock.java
│       └── internal/Counter.java
└── shop.web/
    ├── module-info.java
    └── shop/web/Main.java
```

The folder of a module has the module's name. Inside it, packages are folders as always.

```java
module shop.stock {
    exports shop.stock.api;
}
```

```java
module shop.web {
    requires shop.stock;
}
```

What to know about the file:

- Its name is fixed, `module-info.java`, and it stands at the root of the module, next to the top-level package folder, not inside a package.
- `module`, `requires`, `exports` and the other words are keywords only in this file. Elsewhere they are ordinary identifiers.
- A module name looks like a package name, with dots. By convention it is the name of the module's main package. `requires` takes a module name; `exports` takes a package name. The two are easily mixed up when they look alike.
- A package belongs to one module. Two modules that a third one reads may not contain the same package.
- An empty descriptor, `module shop.web { }`, is legal: a module that needs only `java.base` and offers nothing.
- A descriptor may list `requires java.base;`. It is redundant.

`shop.web` uses the exported class:

```java
System.out.println(Stock.available("KB-21"));
```

`Stock` itself calls `Counter`, a public class in the package `shop.stock.internal`. Inside the module that is ordinary Java. From `shop.web`, `Counter` cannot be named: its package is not exported.

A program can ask about its modules through `Class.getModule()`:

```java
System.out.println(web.isNamed() + " " + web.canRead(stock) + " " + stock.canRead(web) + " "
        + web.canRead(String.class.getModule()));
System.out.println(stock.isExported("shop.stock.api") + " " + stock.isExported("shop.stock.internal") + " "
        + stock.getPackages().contains("shop.stock.internal"));
```

Reading goes one way: `shop.web` reads `shop.stock` and not the reverse. Two modules may not require each other, directly or through others; a cycle is a compile error.

```sh
javac --release 21 -Xlint:all -Werror -d out/basics --module-source-path rules/basics -m shop.web
java --module-path out/basics --module shop.web/shop.web.Main
```

Expected output:

```text
10
shop.web shop.stock java.base
true true false true
true false true
```

## Compiling and Running Modules

**Rule: `javac` is told where the module sources are with `--module-source-path` and which modules to compile with `-m`; `java` is told where the compiled modules are with `--module-path` and what to start with `--module`, as `module/class`.**

The commands of the section above, piece by piece:

| Part | Meaning |
| --- | --- |
| `-d out/basics` | where the compiled modules go; one folder per module is created there |
| `--module-source-path rules/basics` | the folder whose subfolders are the modules |
| `-m shop.web`, or `--module shop.web` | the module to compile; the modules it requires are compiled along with it, as far as it uses them |
| `--module-path out/basics`, or `-p out/basics` | where `java` finds compiled modules: folders or JAR files |
| `--module shop.web/shop.web.Main`, or `-m ...` | the module, a slash, and the full name of the class with `main` |

The options have short and long forms, and the exam uses both:

| Long | Short | Tool |
| --- | --- | --- |
| `--module-path` | `-p` | `javac`, `java`, `jar`, `jdeps`, `jlink` |
| `--module` | `-m` | `javac`, `java` |
| `--describe-module` | `-d` | `java`, `jar` |
| `--class-path` | `-cp`, `-classpath` | `javac`, `java` |

`-d` means different things for the two tools: for `javac` it is the output directory, for `java` it describes a module.

`java` can also tell what it knows without starting a program:

```sh
java --module-path out/basics --describe-module shop.stock
```

```text
shop.stock file:///.../out/basics/shop.stock/
exports shop.stock.api
requires java.base mandated
contains shop.stock.internal
```

`mandated` marks the requirement that nobody wrote. `contains` lists the packages that are not exported. `java --list-modules` prints the modules of the JDK, and with a module path those on it as well.

Code that is compiled and run with `-cp` alone, as in every unit before this one, is not in a named module. It belongs to the unnamed module, which Unit 40 explains.

## Exports, Opens, and Services

**Rule: `exports` gives other modules access to the public types of a package at compile time and at run time; `opens` gives access at run time only, through reflection, and then to private members too.**

Reflection is code that inspects classes while the program runs and reaches fields and methods by name; frameworks do it to fill objects with data. Unit 39 treats it. Here it serves to show the difference between the two directives. The example `rules/opens` has a module with three packages:

```java
module shop.data {
    exports shop.data.exported;
    opens shop.data.opened;
}
```

Another module tries to read one field in each package by reflection:

| Package | Declared | A public field | A private field |
| --- | --- | --- | --- |
| `shop.data.exported` | `exports` | readable | `InaccessibleObjectException` |
| `shop.data.opened` | `opens` | readable | readable |
| `shop.data.closed` | nothing | `IllegalAccessException` | not reachable |

| | `exports p` | `opens p` | both | neither |
| --- | --- | --- | --- | --- |
| `import p.Type;` in another module compiles | yes | no | yes | no |
| reflection on public members at run time | yes | yes | yes | no |
| reflection on private members at run time | no | yes | yes | no |

An opened package cannot be imported by other modules: the compiler looks at `exports` only. A package that must serve both ordinary code and a framework is listed twice.

Both directives have a qualified form, and a whole module can be opened:

| Form | Meaning |
| --- | --- |
| `exports p to a, b;` | only the modules `a` and `b` may use the package |
| `opens p to a;` | only the module `a` may reflect on it |
| `open module m { ... }` | every package of the module is open; such a module contains no `opens` directives |

```sh
javac --release 21 -Xlint:all -Werror -d out/opens --module-source-path rules/opens -m shop.data,shop.tool
java --module-path out/opens --module shop.tool/shop.tool.Main
```

Expected output:

```text
exported, public field:  exported and public
exported, private field: InaccessibleObjectException
opened, private field:   opened: even private fields can be read
closed, public field:    IllegalAccessException
true true false true
```

**Rule: a module that calls for implementations of a service declares `uses`; a module that supplies one declares `provides ... with ...`; neither names the other.**

The example `rules/services` has three modules. One holds the service interface:

```java
module shop.spi {
    exports shop.spi;
}
```

One implements it:

```java
module shop.plain {
    requires shop.spi;

    provides shop.spi.Labeler with shop.plain.PlainLabeler;
}
```

One asks for implementations:

```java
module shop.app {
    requires shop.spi;

    uses shop.spi.Labeler;
}
```

```java
for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
```

`shop.app` does not require `shop.plain` and never names `PlainLabeler`. `ServiceLoader` finds every provider among the modules on the module path. The provider's package is not exported: the implementation class is created for the consumer by the loader, and nobody needs to see its name. Add a second provider module to the path, and the loop runs twice, with no change to `shop.app`.

| Directive | Stands in | Takes |
| --- | --- | --- |
| `uses S;` | the consumer | the service type |
| `provides S with Impl;` | the provider | the service type and one or more implementation classes, separated by commas |

Without the `uses` directive, `ServiceLoader.load` throws `ServiceConfigurationError` when it runs.

```sh
javac --release 21 -Xlint:all -Werror -d out/services --module-source-path rules/services -m shop.app,shop.plain
java --module-path out/services --module shop.app/shop.app.Main
```

Expected output:

```text
[KB-21] from module shop.plain
1 provider, and shop.app requires only: [java.base, shop.spi]
```

## Transitive Dependencies

**Rule: `requires transitive m;` means that every module reading this one also reads `m`; a plain `requires` is not passed on.**

The example `rules/transitive` has three modules in a row. The middle one hands out a type of the first:

```java
public static Price priceOf(String sku) {
```

`Price` belongs to `shop.model`. A caller of `priceOf` gets a `Price` back and must be able to use it. So the middle module passes its requirement on:

```java
module shop.pricing {
    requires transitive shop.model;

    exports shop.pricing;
}
```

The last module requires only the middle one:

```java
module shop.checkout {
    requires shop.pricing;
}
```

and still imports and uses `shop.model.Price`. With a plain `requires shop.model;` in the middle module, that import would not compile, and `shop.checkout` would have to require `shop.model` itself.

The guide for a module author: if a type of another module appears in your exported methods, as a parameter, a return type or a supertype, require that module transitively.

A chain of transitive requirements carries on: if A requires B transitively and B requires C transitively, whoever reads A reads B and C.

One more modifier exists: `requires static m;` makes a module needed for compiling and optional when the program runs.

```sh
javac --release 21 -Xlint:all -Werror -d out/transitive --module-source-path rules/transitive -m shop.checkout
java --module-path out/transitive --module shop.checkout/shop.checkout.Main
```

Expected output:

```text
Price[sku=KB-21, cents=1400] true true
[java.base, shop.pricing]
```

## What One Module May Use of Another

**Rule: code in module A may use a type of module B at compile time only if A reads B, B exports the type's package to A, and the type is public.**

The whole unit in one table. `Stock` is a public class in package `shop.stock.api` of module `shop.stock`, and `shop.web` wants to use it:

| `shop.web` says | `shop.stock` says | Result in `shop.web` |
| --- | --- | --- |
| nothing | `exports shop.stock.api;` | Error: the package is not visible; `shop.web` does not read `shop.stock`. |
| `requires shop.stock;` | nothing | Error: the package is not visible; `shop.stock` does not export it. |
| `requires shop.stock;` | `exports shop.stock.api to shop.admin;` | Error: not exported to `shop.web`. |
| `requires shop.stock;` | `opens shop.stock.api;` | Error at compile time. Reflection would work at run time. |
| `requires shop.stock;` | `exports shop.stock.api;` | Compiles. |
| `requires shop.other;`, where `shop.other` has `requires transitive shop.stock;` | `exports shop.stock.api;` | Compiles. |
| `requires shop.other;`, where `shop.other` has `requires shop.stock;` | `exports shop.stock.api;` | Error: `shop.web` does not read `shop.stock`. |

The compiler's message names which of the conditions failed. "Does not read it" points at `requires`; "does not export it" points at `exports`.

## Exam Traps

Each trap is a folder in [`traps/`](traps) that holds a small set of modules, one subfolder per module, and a file `Case.txt` that states what must happen. The corrected version is next to it, as `Trap01Fixed`. To try one, go into its folder and compile all its files, for example:

```text
javac -d out --module-source-path . shop.stock/module-info.java shop.stock/shop/stock/api/Stock.java shop.web/module-info.java shop.web/shop/web/Main.java
java --module-path out --module shop.web/shop.web.Main
```

**Trap 1: using a module without requiring it.**

```java
module shop.web {
}
```

```text
error: package shop.stock.api is not visible
  (package shop.stock.api is declared in module shop.stock, but module shop.web does not read it)
```

That `shop.stock` exports the package is not enough. Fix: `requires shop.stock;`.

**Trap 2: a public class in a package that is not exported.**

```java
import shop.stock.internal.Counter;
```

```text
error: package shop.stock.internal is not visible
  (package shop.stock.internal is declared in module shop.stock, which does not export it)
```

Fix: use the exported API; or, as the author of `shop.stock`, export the package.

**Trap 3: two modules that require each other.**

```java
module shop.orders {
    requires shop.billing;
```

```java
module shop.billing {
    requires shop.orders;
```

```text
error: cyclic dependence involving shop.orders
```

Fix: remove one direction, if need be by moving the shared types into a third module.

**Trap 4: a requirement that is not passed on.**

```java
module shop.pricing {
    requires shop.model;
```

```text
error: package shop.model is not visible
  (package shop.model is declared in module shop.model, but module shop.checkout does not read it)
```

`shop.checkout` requires `shop.pricing` and receives a `shop.model.Price` from it. Fix: `requires transitive shop.model;` in `shop.pricing`.

**Trap 5: a qualified export to someone else.**

```java
module shop.stock {
    exports shop.stock.api to shop.admin;
}
```

```text
error: package shop.stock.api is not visible
  (package shop.stock.api is declared in module shop.stock, which does not export it to module shop.web)
```

Fix: add the module to the list, `to shop.admin, shop.web`.

**Trap 6: the same package in two modules.**

```java
module shop.web {
    requires shop.a;
    requires shop.b;
}
```

Both export a package named `shop.util`.

```text
error: module shop.web reads package shop.util from both shop.a and shop.b
```

Fix: every package in one module only.

**Trap 7: exporting a package that has no classes.**

```java
exports shop.stock.reports;
```

```text
error: package is empty or does not exist: shop.stock.reports
```

Fix: remove the directive, or create the package.

**Trap 8: reflection on private members of an exported package.**

```java
field.setAccessible(true);
```

The package is exported, not opened. Compiles, finds the field, and throws `InaccessibleObjectException` at this line. Fix: `opens shop.data;` in the module of the class.

**Trap 9: a package name after `requires`.**

```java
module shop.web {
    requires shop.stock.api;
}
```

```text
error: module not found: shop.stock.api
```

Fix: `requires` takes the module, `shop.stock`.

## Worked Trace

The two descriptors of the main example:

`module-info.java`:

```java
module store.catalog {
    exports ecommerce.catalog.api;
    exports ecommerce.catalog.spi;

    provides ecommerce.catalog.spi.ProductLabeler
            with ecommerce.catalog.internal.StandardProductLabeler;
}
```

`module-info.java`:

```java
module store.application {
    requires store.catalog;

    uses ecommerce.catalog.spi.ProductLabeler;
}
```

`store.catalog` has three packages. `ecommerce.catalog.api` holds `Catalog` and `Product`, which any module may use. `ecommerce.catalog.spi` holds the service interface `ProductLabeler`. `ecommerce.catalog.internal` holds the repository and the one implementation of the labeller; it is not exported.

| Line of output | Why |
| --- | --- |
| `Application module: store.application` | `getModule().getName()` on the application class. |
| `Catalog module: store.catalog` | The application reads the catalog module, since it requires it, and uses the exported class `Catalog`. |
| `Products: [KB-21 - Keyboard, HD-5 - Drive]` | The application asks `ServiceLoader` for a `ProductLabeler`. Its descriptor declares `uses`; the catalog's descriptor declares `provides ... with ecommerce.catalog.internal.StandardProductLabeler`. The loader creates that object. The application never names the class and could not: its package is internal. |
| `Provider package exported: false` | `isExported("ecommerce.catalog.internal")` on the catalog module. |

Here the provider is in the same module as the service interface. It could as well be in a third module, as in the example `rules/services`.

The compile command names both modules after `-m`. The run command names the application module and its main class; `store.catalog` is found on the module path because the application requires it.

## Quiz

Every question except the ninth has a folder in [`quiz/`](quiz) with its modules and a `Case.txt` that states the result. The files shown are the ones that matter; the folder has the rest. Decide on your answer first, then compile and run the folder as described under Exam Traps.

1. What is the result of compiling these two modules? `Stock` and `Counter` are public classes with a public static method each. (Objective: Packaging and Deploying Java Code)

`shop.stock/module-info.java`:

```java
module shop.stock {
    exports shop.stock.api;
}
```

`shop.web/module-info.java`:

```java
module shop.web {
    requires shop.stock;
}
```

`shop.web/shop/web/Main.java`:

```java
package shop.web;

import shop.stock.api.Stock;
import shop.stock.internal.Counter;

public class Main {
    public static void main(String[] args) {
        System.out.println(Stock.available("KB-21") + Counter.count("KB-21"));
    }
}
```

- [ ] A. It compiles and prints `510`.
- [ ] B. It does not compile: `shop.web` does not read `shop.stock`.
- [ ] C. It does not compile: the package `shop.stock.internal` is not exported.
- [ ] D. It does not compile: both packages are not exported to `shop.web`.
- [ ] E. It compiles and fails when run with `IllegalAccessError`.

<details><summary>Show answer</summary>

C. `shop.web` requires `shop.stock`, and `shop.stock.api` is exported, so the first import is fine. `shop.stock.internal` is not exported: the second import is rejected, although `Counter` is public. A ignores the module boundary. B is wrong because the `requires` is there. D is wrong about the first package. E is wrong: the compiler finds this.

[Read more](#what-one-module-may-use-of-another)
</details>

<br>

2. What does this code print? (Objective: Packaging and Deploying Java Code)

`shop.stock/module-info.java`:

```java
module shop.stock {
    exports shop.stock.api to shop.web;
}
```

`shop.web/module-info.java`:

```java
module shop.web {
    requires shop.stock;
}
```

`shop.web/shop/web/Main.java`:

```java
package shop.web;

import shop.stock.api.Stock;

public class Main {
    public static void main(String[] args) {
        Module web = Main.class.getModule();
        Module stock = Stock.class.getModule();
        System.out.println(stock.isExported("shop.stock.api") + " " + stock.isExported("shop.stock.api", web) + " "
                + stock.isExported("shop.stock.internal", web) + " " + web.canRead(stock) + " "
                + stock.canRead(web) + " " + web.canRead(Object.class.getModule()));
    }
}
```

- [ ] A. `false true false true false true`
- [ ] B. `true true false true false true`
- [ ] C. `false true false true true true`
- [ ] D. `true true true true false true`
- [ ] E. `false true false true false false`

<details><summary>Show answer</summary>

A. The export is qualified. `isExported(package)` with one argument asks "exported to everybody?": `false`. Asked for `shop.web`, it is `true`. The internal package is exported to nobody. `shop.web` reads `shop.stock`, not the other way round. Every module reads `java.base`. B treats a qualified export as a general one. C makes reading mutual. D exports the internal package. E forgets the implicit requirement of `java.base`.

[Read more](#exports-opens-and-services)
</details>

<br>

3. What is the result of compiling these modules? `shop.model` exports the package `shop.model`, and `shop.stock` exports the package `shop.stock`. (Objective: Packaging and Deploying Java Code)

`shop.web/module-info.java`:

```java
module shop.web {
    requires transitive shop.model;
    requires shop.stock;

    exports shop.web;
}
```

`shop.app/module-info.java`:

```java
module shop.app {
    requires shop.web;
}
```

`shop.app/shop/app/Main.java`:

```java
package shop.app;

import shop.model.Price;
import shop.stock.Level;
import shop.web.Page;

public class Main {
    public static void main(String[] args) {
        Price price = Page.price();
        Level level = Page.level();
        System.out.println(price.cents() + level.units());
    }
}
```

- [ ] A. It compiles.
- [ ] B. It does not compile, because of `import shop.model.Price;` only.
- [ ] C. It does not compile, because of `import shop.stock.Level;` only.
- [ ] D. It does not compile, because of both of those imports.
- [ ] E. It does not compile, because of `import shop.web.Page;`.

<details><summary>Show answer</summary>

C. `shop.app` requires `shop.web`. `shop.web` requires `shop.model` transitively, so `shop.app` reads `shop.model` too. It requires `shop.stock` without `transitive`, so `shop.app` does not read `shop.stock`, although a method of `Page` returns a `Level`. A and B have the two requirements the wrong way round or ignore the difference. D ignores `transitive`. E is wrong: `shop.web` is required and its package exported.

[Read more](#transitive-dependencies)
</details>

<br>

4. What does this code print? `shop.core` exports `shop.core`. (Objective: Packaging and Deploying Java Code)

`shop.model/module-info.java`:

```java
module shop.model {
    requires transitive shop.core;

    exports shop.model;
}
```

`shop.pricing/module-info.java`:

```java
module shop.pricing {
    requires transitive shop.model;

    exports shop.pricing;
}
```

`shop.app/module-info.java`:

```java
module shop.app {
    requires shop.pricing;
}
```

`shop.app/shop/app/Main.java`:

```java
package shop.app;

import shop.core.Sku;
import shop.model.Price;
import shop.pricing.PriceList;

public class Main {
    public static void main(String[] args) {
        Price price = PriceList.priceOf("KB-21");
        Sku sku = price.sku();
        Module app = Main.class.getModule();
        System.out.println(sku.code() + " " + app.canRead(Sku.class.getModule()) + " "
                + app.getDescriptor().requires().size() + " " + Sku.class.getModule().canRead(app));
    }
}
```

- [ ] A. `KB-21 true 2 false`
- [ ] B. `KB-21 true 4 false`
- [ ] C. `KB-21 false 2 false`
- [ ] D. `KB-21 true 1 false`
- [ ] E. It does not compile, because `shop.app` does not require `shop.core`.

<details><summary>Show answer</summary>

A. `shop.pricing` passes on `shop.model`, which passes on `shop.core`: `shop.app` reads all three and may import `Sku`. Its own descriptor still lists two requirements, the one it wrote and the implicit `java.base`. `shop.core` requires nothing but `java.base` and does not read `shop.app`. B counts the modules it reads. C stops the chain after one step. D leaves out `java.base`. E ignores `transitive`.

[Read more](#transitive-dependencies)
</details>

<br>

5. What does this code print? `Info` has a public field `name` and a private field `secret`; `Settings` has a private field `secret`. (Objective: Packaging and Deploying Java Code)

`shop.data/module-info.java`:

```java
module shop.data {
    exports shop.data.pub;
    opens shop.data.conf to shop.audit;
}
```

`shop.tool/shop/tool/Main.java`:

```java
package shop.tool;

import java.lang.reflect.Field;

public class Main {
    static String read(String className, String fieldName) {
        try {
            Class<?> type = Class.forName(className);
            Field field = type.getDeclaredField(fieldName);
            field.setAccessible(true);
            return String.valueOf(field.get(type.getDeclaredConstructor().newInstance()));
        } catch (ReflectiveOperationException | RuntimeException problem) {
            return problem.getClass().getSimpleName();
        }
    }

    public static void main(String[] args) {
        System.out.println(read("shop.data.pub.Info", "name") + " " + read("shop.data.pub.Info", "secret") + " "
                + read("shop.data.conf.Settings", "secret"));
    }
}
```

- [ ] A. `name InaccessibleObjectException InaccessibleObjectException`
- [ ] B. `name secret setting`
- [ ] C. `name InaccessibleObjectException setting`
- [ ] D. `name secret InaccessibleObjectException`
- [ ] E. `InaccessibleObjectException InaccessibleObjectException InaccessibleObjectException`

<details><summary>Show answer</summary>

A. The code runs in `shop.tool`. `shop.data.pub` is exported: its public field can be read, its private field cannot be made accessible. `shop.data.conf` is opened, but to `shop.audit` only, so for `shop.tool` it is closed. B ignores the module altogether. C treats the qualified `opens` as a general one. D lets `exports` allow private access. E forbids reflection on public members of an exported package.

[Read more](#exports-opens-and-services)
</details>

<br>

6. What does this code print? `shop.plain` and `shop.fancy` each provide the service; their labellers return `[KB]` and `*KB*`. (Objective: Packaging and Deploying Java Code)

`shop.fancy/module-info.java`:

```java
module shop.fancy {
    requires shop.spi;

    provides shop.spi.Labeler with shop.fancy.FancyLabeler;
}
```

`shop.app/module-info.java`:

```java
module shop.app {
    requires shop.spi;

    uses shop.spi.Labeler;
}
```

`shop.app/shop/app/Main.java`:

```java
package shop.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ServiceLoader;
import shop.spi.Labeler;

public class Main {
    public static void main(String[] args) {
        List<String> labels = new ArrayList<>();
        for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
            labels.add(labeler.label("KB"));
        }
        Collections.sort(labels);
        System.out.println(labels + " " + Main.class.getModule().getDescriptor().requires().size());
    }
}
```

- [ ] A. `[*KB*, [KB]] 2`
- [ ] B. `[] 2`
- [ ] C. `[*KB*, [KB]] 4`
- [ ] D. `[[KB]] 2`
- [ ] E. It does not compile, because `shop.app` requires neither provider module.

<details><summary>Show answer</summary>

A. `ServiceLoader` finds both providers on the module path; the consumer names neither. The list is sorted, and `*` comes before `[`. The descriptor of `shop.app` has two requirements, `shop.spi` and the implicit `java.base`. B thinks providers must be required to be found. C counts the providers as requirements. D finds one provider only. E is wrong: not requiring the providers is the point of a service.

[Read more](#exports-opens-and-services)
</details>

<br>

7. What is the result? `shop.plain` provides the service `shop.spi.Labeler`. (Objective: Packaging and Deploying Java Code)

`shop.app/module-info.java`:

```java
module shop.app {
    requires shop.spi;
}
```

`shop.app/shop/app/Main.java`:

```java
package shop.app;

import java.util.ServiceLoader;
import shop.spi.Labeler;

public class Main {
    public static void main(String[] args) {
        System.out.println("looking for labelers");
        for (Labeler labeler : ServiceLoader.load(Labeler.class)) {
            System.out.println(labeler.label("KB"));
        }
        System.out.println("done");
    }
}
```

- [ ] A. `looking for labelers`, `[KB]`, `done`
- [ ] B. `looking for labelers`, `done`
- [ ] C. `looking for labelers`, then a `ServiceConfigurationError`
- [ ] D. It does not compile, because the `uses` directive is missing.
- [ ] E. Nothing is printed; the JVM refuses to start.

<details><summary>Show answer</summary>

C. The descriptor has no `uses shop.spi.Labeler;`. The compiler does not check that, since `ServiceLoader.load` is an ordinary method call. When it runs, the loader refuses to serve a module that has not declared the use. A ignores the missing directive. B thinks the loader finds nothing and says nothing. D expects a compile error. E expects a failure at start-up, which a missing required module would cause.

[Read more](#exports-opens-and-services)
</details>

<br>

8. Choose two. Which lines of this descriptor do not compile? The module has one package, `shop.app`, with a public class `Task` that implements `Runnable` and has a public constructor without parameters. (Objective: Packaging and Deploying Java Code)

`shop.app/module-info.java`:

```java
module shop.app {
    requires java.base;
    requires transitive java.logging;
    exports shop.app;
    exports shop.app.internal;
    opens shop.app;
    uses java.lang.Runnable;
    provides java.lang.Runnable with shop.app.Task;
    provides java.lang.Comparable with shop.app.Task;
}
```

- [ ] A. `requires java.base;`
- [ ] B. `requires transitive java.logging;`
- [ ] C. `exports shop.app.internal;`
- [ ] D. `opens shop.app;`
- [ ] E. `provides java.lang.Runnable with shop.app.Task;`
- [ ] F. `provides java.lang.Comparable with shop.app.Task;`

<details><summary>Show answer</summary>

C and F. The module has no package `shop.app.internal`, and a package without classes cannot be exported. `Task` does not implement `Comparable`, so it cannot be provided as one. A is redundant and legal. B requires a module of the JDK. D opens a package that is also exported, which is allowed. E provides a class that implements the service type.

[Read more](#module-descriptor-mechanics)
</details>

<br>

9. The compiled modules are in the folder `out`. Which command starts the class `shop.web.Main` of the module `shop.web`? This question has no folder; the commands of this unit are run by the verifier in the lesson itself. (Objective: Packaging and Deploying Java Code)

- [ ] A. `java --module-path out --module shop.web/shop.web.Main`
- [ ] B. `java --module-path out --module shop.web.Main`
- [ ] C. `java -cp out -m shop.web/shop.web.Main`
- [ ] D. `java -p out -d shop.web/shop.web.Main`
- [ ] E. `java --module-source-path out -m shop.web/shop.web.Main`

<details><summary>Show answer</summary>

A. The module path says where the modules are, and `--module` takes the module name, a slash and the class name. `-p out -m shop.web/shop.web.Main` is the same in short form. B leaves out the module name. C puts the modules on the class path, where their descriptors are ignored. D uses `-d`, which for `java` describes a module. E uses an option of `javac`.

[Read more](#compiling-and-running-modules)
</details>

<br>

10. What does this code print? `Info` and `Keys` each have a private field `secret`, with the values `public package` and `hidden package`. (Objective: Packaging and Deploying Java Code)

`shop.data/module-info.java`:

```java
open module shop.data {
    exports shop.data.pub;
}
```

`shop.tool/shop/tool/Main.java`:

```java
package shop.tool;

import java.lang.reflect.Field;

public class Main {
    static String read(String className) throws ReflectiveOperationException {
        Class<?> type = Class.forName(className);
        Field field = type.getDeclaredField("secret");
        field.setAccessible(true);
        return String.valueOf(field.get(type.getDeclaredConstructor().newInstance()));
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Module data = Class.forName("shop.data.pub.Info").getModule();
        System.out.println(read("shop.data.pub.Info") + ", " + read("shop.data.hidden.Keys") + ", "
                + data.getDescriptor().isOpen() + " " + data.isExported("shop.data.hidden"));
    }
}
```

- [ ] A. `public package, hidden package, true true`
- [ ] B. `public package, hidden package, true false`
- [ ] C. An `InaccessibleObjectException` for `Info`
- [ ] D. `public package`, then an `IllegalAccessException` for `Keys`
- [ ] E. It does not compile, because `shop.data.hidden` is not exported.

<details><summary>Show answer</summary>

A. `open module` opens every package of the module for reflection at run time, the exported one and the one that is not exported. Both private fields can be read. The descriptor reports that the module is open, and at run time an open package counts as exported. B applies the compile-time view to the last answer. C and D apply the rules of a module that is not open. E is wrong: the code never names `Keys` in an import; it uses the class name as a string, which the compiler does not check.

[Read more](#exports-opens-and-services)
</details>

## Practice Lab

Build four modules in a folder of your own, with one subfolder per module, and compile and run them from the command line.

1. `orders.model` has the package `orders.model` with a record `Line` (product code, quantity, price in cents) and a method `subtotal()`. It exports the package.
2. `orders.pricing` has three packages. `orders.pricing` holds a class `Calculator` with `static int total(List<Line> lines)`. `orders.pricing.spi` holds an interface `Discount` with `int apply(Line line, int cents)`. `orders.pricing.internal` holds a class `Rounding` with a static method that rounds an amount down to a multiple of 10.
3. `Calculator.total` takes each line's subtotal, passes it through every `Discount` that `ServiceLoader` finds, adds up the results and rounds the sum.
4. Write the descriptor of `orders.pricing`. Decide for each of the three packages whether it is exported, which requirement must be transitive and why, and which directive the use of `ServiceLoader` needs.
5. `orders.rules` has a class `BulkDiscount` that implements `Discount`: ten percent off for a line with a quantity of 3 or more. Write its descriptor. It exports nothing.
6. `orders.app` has a class `Main`. Its descriptor contains one `requires` directive. Decide which.
7. `Main` computes the total for the lines `KB-21`, 3 at 1,405 cents, and `MS-10`, 1 at 900 cents, and prints it.
8. On a second line, `Main` prints: whether its module reads the module of `Line`; whether the pricing module exports its internal package; whether it exports its `spi` package; and the number of requirements in the descriptor of `orders.app`.
9. Compile with `javac -d out --module-source-path . -m orders.app,orders.rules` and run with `java -p out -m orders.app/orders.app.Main`. Write down the two lines you expect first. Then compile with `-m orders.app` alone, run again, and explain the new total.
10. In `Main`, add `import orders.pricing.internal.Rounding;` and read the compiler's message. Then remove the word `transitive` from `orders.pricing` and read the message again.

Try it before you open the model solution in [`solution/OrderDesk`](solution/OrderDesk). The expected output is in its `Case.txt`.

## What Next

[Unit 39](../39-jpms-services-and-reflection/unit-39.md) goes further into services and into reflection, the two places where modules and running code meet.
