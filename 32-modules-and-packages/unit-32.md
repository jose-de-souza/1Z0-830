# Modules and Packages

## Goal

Packages organize names; modules declare strong, explicit dependencies.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ModulesExample.java
java ModulesExample
```

## Packages, Imports, and Accessibility

A package groups related top-level types and prevents name collisions. A source file normally begins with one optional `package` declaration, then imports, then type declarations. Importing a type does not grant access to a non-public type, and importing a package with `*` does not include its subpackages. Types in `java.lang` need no import. The small examples use the unnamed package to keep compilation independent; production code should use meaningful named packages.

Access control combines member modifiers with package boundaries. Package-private members have no modifier and are visible only within their package. `protected` adds access in subclasses, subject to rules for cross-package access. The Java compiler resolves simple names using the current package, explicit single-type imports, on-demand imports, and `java.lang`; conflicting imports make a simple name ambiguous.

A static import names accessible static members of a type: `import static java.lang.Math.PI` imports one field and `import static java.lang.Math.*` imports accessible members on demand. It does not import instance members or bypass access control. Two single-static imports with the same simple name conflict at declaration; on-demand imports become ambiguous when code uses a shared name. Qualifying the member resolves ambiguity.

## JPMS

A named module is described by `module-info.java`. `requires` declares a readable dependency. `exports package.name` exposes public types in that package for ordinary compilation and use. `opens package.name` grants deep reflection, typically for frameworks. `uses` declares a service consumer and `provides Service with Implementation` declares an implementation. The `java.base` module is implicitly readable by every named module and contains fundamental APIs such as `java.lang` and `java.util`; the example imports `List` from it.

The class path produces the unnamed module, which reads all named modules. The module path resolves named modules and enforces declared readability and exports. Automatic modules ease migration but have derived names and broad behavior; move toward explicit descriptors deliberately.

## Reading the Example

The source ordinarily imports `List` and statically imports `Math.PI` and `Math.min`. The unqualified uses are legal because both members are static and accessible. This class remains classpath code in the unnamed module. Build and run named modules in Units 41 and 42.

## First Mental Model

A package organizes names. A module declares which packages and dependencies are visible across a larger application boundary.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| package | A namespace that groups Java types. |
| module | A named set of packages with explicit dependencies and exports. |
| requires | A module directive declaring a dependency. |
| exports | A module directive exposing a package API. |

## Exam Traps

- `exports` is not the same as `opens`.
- A public class in an unexported package is not accessible to other modules.
- `requires transitive` lets readers of this module read the dependency too.
- One source file cannot declare two packages.
- Static imports name members of a type, not packages, and shared unqualified names can be ambiguous.

## Quiz

1. Which directive permits compile-time access to a module's public package API? 

   - [ ] A. `opens` 
   - [ ] B. `exports` 
   - [ ] C. `uses` 
   - [ ] D. `provides`

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. Which static imports are legal?

   - [ ] A. `import static java.lang.Math.PI;`
   - [ ] B. `import static java.lang.Math.*;`
   - [ ] C. `import static java.lang.*;`
   - [ ] D. `import static java.lang.Math;`

<details>
<summary>Show answer</summary>


A and B. Static imports target members declared by a type, not a package or the type declaration itself.

</details>

<br>

3. Which module is implicitly readable by every named module? 

   - [ ] A. `java.sql` 
   - [ ] B. `java.base` 
   - [ ] C. unnamed module 
   - [ ] D. `java.desktop`

<details>
<summary>Show answer</summary>

B.

</details>

## Debugging

For a visibility error, separate package access from module readability and exports. Check the package declaration, module name, `requires` directive, and whether the providing module exports the package.

## Practice Lab

**Challenge:** Create a scratch package with single-member and on-demand static imports. Introduce two static members with the same name, observe ambiguity, and repair it with qualification. Compile with `javac -d out`. **Verify:** distinguish package, import, static import, unnamed module, and named module.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
