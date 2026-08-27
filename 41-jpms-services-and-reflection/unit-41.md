# JPMS Services and Reflective Access

## Goal

Compile and run a real multi-module application that exports an API, opens a package for reflection, and connects service consumers to providers without a direct provider dependency.

## Run This Unit Independently

Open a terminal in this unit's directory. These commands work in PowerShell, Command Prompt, bash, and zsh:

```text
javac --module-source-path src -d mods -m catalog.api,catalog.provider,catalog.app
java --module-path mods -m catalog.app/catalog.app.Main
java --module-path mods --describe-module catalog.api
java --module-path mods --show-module-resolution -m catalog.app/catalog.app.Main
java --list-modules
```

## Module Graph and Descriptors

A named module is declared by `module-info.java`. `requires other.module` adds a readability edge: code in the requiring module can refer to accessible types in the required module. Every named module implicitly requires `java.base`. `requires transitive` makes a dependency readable to modules that require the current module; `requires static` makes a dependency optional at runtime but required at compilation when referenced.

`exports package.name` exposes the package's public API to every module, while a qualified export names selected target modules. Public alone is insufficient across a module boundary when the package is not exported. Packages in one named module cannot be split across other named modules in the same configuration.

## Exports, Opens, and Reflection

Exports govern ordinary compiled access. Opens govern deep reflective access to non-public members. `opens package.name` opens one package; `open module` opens every package. Qualified opens restrict reflective access to named target modules. Reflection over public members can still depend on readability and exports; frameworks that inspect private fields commonly need opens.

The API module exports `catalog.api`, exports `catalog.api.model` only to `catalog.app`, and separately opens the model package. The app's ordinary import requires the qualified export; opens alone would not make that import compile. Its current reflection uses public record metadata, but the opens directive demonstrates where a serialization or dependency-injection framework's deeper reflective boundary belongs.

## Services, Providers, and Consumers

A service is an interface or abstract class in an API module. A consumer declares `uses service.Type` and calls `ServiceLoader.load`. A provider module declares `provides service.Type with implementation.Type`. The implementation must be a valid provider, and the consumer does not require the provider module directly.

Service binding adds observable providers when the module graph is resolved. This keeps API, implementation, and application dependencies pointed in one direction. A provider package does not need to be exported merely so ServiceLoader can instantiate its provider.

Discovery asks which modules are observable from the runtime image and module path: `--list-modules` lists them and `--describe-module` prints one descriptor. Resolution selects roots and follows dependencies for a launch; `--show-module-resolution` traces that graph. `jdeps` instead performs static dependency analysis on compiled artifacts. These tools answer related but different questions.

## Automatic and Unnamed Modules

Code on the classpath belongs to the unnamed module, which reads all observable modules but cannot be required by name. A non-modular JAR placed on the module path becomes an automatic module. Its name comes from `Automatic-Module-Name` when present or is derived from the filename; filename-derived names are fragile.

Automatic modules read all other modules and export all packages, easing migration but weakening encapsulation. A common migration order is to stabilize JAR names, add `Automatic-Module-Name`, remove split packages and internal API use, then introduce descriptors from dependencies toward applications.

## Reading the Example

Start with the three descriptors and draw the readability graph. Notice that `catalog.app` requires only the API, yet ServiceLoader finds the provider. Then trace the exported API type and separately identify the package opened for reflective frameworks.

## First Mental Model

JPMS resolves a graph before code runs. Requires controls reading, exports controls normal API access, opens controls deep reflection, and services invert the dependency from consumer-to-provider into declarations around a shared API.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| readability | Permission for one module to refer to another module's accessible types. |
| export | A package exposed for ordinary public API access. |
| open | A package exposed for deep reflection. |
| service provider | An implementation registered for discovery through ServiceLoader. |

## Exam Traps

- `requires` does not export the required module's packages.
- `exports` does not grant unrestricted access to private members.
- A service consumer declares `uses`; a provider declares `provides ... with`.
- The consumer should not require a provider merely to discover it.
- Automatic-module names derived from filenames can change when files are renamed.

## Quiz

1. Which directive allows ordinary access to a module's public package API?

   - [ ] A. `exports`
   - [ ] B. `opens`
   - [ ] C. `uses`
   - [ ] D. `provides`

<details>
<summary>Show answer</summary>

A. Exports controls ordinary package API access.

</details>

<br>

2. Choose two. Which service directives belong to their stated roles?

   - [ ] A. Consumer: `uses catalog.api.GreetingService`
   - [ ] B. Provider: `provides catalog.api.GreetingService with catalog.provider.EnglishGreetingService`
   - [ ] C. Consumer: `exports catalog.provider`
   - [ ] D. Provider: `uses catalog.app.Main`

<details>
<summary>Show answer</summary>

A and B. The consumer requests a service; the provider registers an implementation.

</details>

<br>

3. What does a non-modular JAR become when placed on the module path?

   - [ ] A. An automatic module
   - [ ] B. The unnamed package
   - [ ] C. A service provider automatically
   - [ ] D. A runtime image

<details>
<summary>Show answer</summary>

A. Automatic modules provide a migration bridge for JARs without descriptors.

</details>

## Debugging

For a module failure, separate discovery, resolution, ordinary access, and deep reflection. Use list/describe for observability, resolution tracing for the launch graph, and `jdeps` for static dependencies. Then check requires, exports, opens, or service registration.

## Practice Lab

Add a provider and select it by `language()`. Capture and interpret list, describe, resolution, and `jdeps` output. Break a qualified export and reflective opening separately, recording which phase fails and why.

Build a four-module runnable application. Draw the module graph before and after each descriptor change, then record and explain the resulting compiler or runtime diagnostic.