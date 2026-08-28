[Index](../README.md)

# JARs, Dependency Analysis, and Runtime Images

## Goal

Take one e-commerce release feature from source files to verified deployment artifacts. You will compile a three-module application, package versioned modular JARs and a legacy executable JAR, inspect manifests and descriptors, analyze dependencies with `jdeps`, create and inspect a JMOD, and link a platform-specific runtime image.

The important skill is not memorizing commands in isolation. It is knowing which stage owns each fact, which tool can verify that fact, and which artifact is suitable for the next stage.

## Vocabulary and Purpose

Compilation, packaging, resolution, analysis, linking, and installation are separate operations.

| Term | Meaning in this unit |
| --- | --- |
| class file | JVM bytecode and metadata produced by `javac`. |
| exploded module | A directory containing one module's descriptor, classes, and resources. |
| JAR | A ZIP-format archive for classes, resources, and metadata. |
| manifest | Main JAR metadata in `META-INF/MANIFEST.MF`. |
| modular JAR | A JAR containing `module-info.class`. |
| automatic module | A non-modular JAR treated as a named module on the module path. |
| unnamed module | The module containing class-path code. |
| module path | Locations searched for observable modules. |
| dependency analysis | Inspection of class-level and module-level dependencies. |
| JMOD | A module packaging format accepted by linking tools, not by the Java launcher. |
| runtime image | A platform-specific Java runtime containing a resolved module graph. |
| application image | A platform-specific application directory, commonly created by `jpackage`. |
| installer | A platform-native package such as an MSI, PKG, or DEB. |

The release feature has this module graph:

```text
deploy.app ----requires----> shipping.rules ----requires transitive----> order.api
                                  |
                                  +-------------requires-------------> java.logging
```

`deploy.app` can use `OrderSnapshot` without directly requiring `order.api` because `shipping.rules` requires it transitively. The linked image must nevertheless contain every resolved module.

## Run This Unit Independently

Open a terminal in this unit's directory. First compile all explicit modules and the legacy class-path program:

```text
javac --release 21 -Xlint:all -Werror --module-source-path src -d mods -m order.api,shipping.rules,deploy.app
javac --release 21 -Xlint:all -Werror -d legacy-classes legacy-src/legacy/report/Main.java
```

Package three modular JARs. The application command adds both compiled classes and its properties resource:

Create the module-library directory with the syntax for the current shell.

PowerShell:

```powershell
New-Item -ItemType Directory -Force mlib | Out-Null
```

Command Prompt:

```bat
if not exist mlib mkdir mlib
```

POSIX-compatible shell:

```bash
mkdir -p mlib
```

```text
jar --create --file mlib/order.api.jar --module-version 41.0 -C mods/order.api .
jar --create --file mlib/shipping.rules.jar --module-version 41.0 -C mods/shipping.rules .
jar --create --file mlib/deploy.app.jar --main-class deploy.app.Main --module-version 41.0 -C mods/deploy.app . -C resources/deploy.app .
jar --create --file legacy-report.jar --manifest legacy-manifest.mf -C legacy-classes .
```

Run the modular application, the class-path executable JAR, and that same non-modular JAR as an automatic module:

```text
java --module-path mlib -m deploy.app
java -jar legacy-report.jar
java --module-path legacy-report.jar -m legacy.report/legacy.report.Main
```

The modular application prints four lines. The module count depends on the runtime graph, so it is intentionally not a fixed expected number:

```text
release=41.0 channel=training modules=<resolved-module-count>
orders=2 subtotal=14500 shipping=1700 total=16200
O-4101 zone=LOCAL shipping=500 total=9400
O-4102 zone=NATIONAL shipping=1200 total=6800
```

Inspect artifacts and dependencies:

```text
jar --list --file mlib/deploy.app.jar
jar --describe-module --file mlib/deploy.app.jar
jar --describe-module --file legacy-report.jar
jdeps --module-path mlib --list-deps --module deploy.app
jdeps --module-path mlib --print-module-deps --module deploy.app
jdeps --jdk-internals legacy-report.jar
```

Create and inspect a JMOD:

```text
jmod create --class-path mods/shipping.rules --module-version 41.0 shipping.rules.jmod
jmod describe shipping.rules.jmod
jmod list shipping.rules.jmod
```

Link the application and its Java runtime:

```text
jlink --module-path mlib --add-modules deploy.app --launcher order-release=deploy.app --output image --strip-debug --no-header-files --no-man-pages --compress=zip-6
```

Launch and inspect the image with the syntax for the current platform.

PowerShell:

```powershell
.\image\bin\order-release.bat
.\image\bin\java.exe --list-modules
```

Command Prompt:

```bat
image\bin\order-release.bat
image\bin\java.exe --list-modules
```

POSIX-compatible shell:

```bash
./image/bin/order-release
./image/bin/java --list-modules
```

Remove generated artifacts after completing the unit.

PowerShell:

```powershell
Remove-Item -Recurse -Force mods, legacy-classes, mlib, image
Remove-Item -Force legacy-report.jar, shipping.rules.jmod
```

Command Prompt:

```bat
rmdir /s /q mods
rmdir /s /q legacy-classes
rmdir /s /q mlib
rmdir /s /q image
del /q legacy-report.jar shipping.rules.jmod
```

POSIX-compatible shell:

```bash
rm -rf mods legacy-classes mlib image
rm -f legacy-report.jar shipping.rules.jmod
```

## Minimal Runnable Example

The source path has one immediate directory per module:

```text
src/
|-- order.api/
|   |-- module-info.java
|   `-- release/order/...
|-- shipping.rules/
|   |-- module-info.java
|   `-- release/shipping/...
`-- deploy.app/
    |-- module-info.java
    `-- deploy/app/...
```

The middle module exposes a shipping API whose signatures contain order types:

```java
module shipping.rules {
    requires transitive order.api;
    requires java.logging;
    exports release.shipping;
}
```

The application therefore needs only:

```java
module deploy.app {
    requires shipping.rules;
}
```

`javac` compiles the graph into one exploded directory per module:

```text
javac --release 21 -Xlint:all -Werror \
      --module-source-path src \
      -d mods \
      -m order.api,shipping.rules,deploy.app
```

The backslashes above illustrate visual grouping, not a portable command. Use the single-line command from the run section in a terminal.

`javac` copies neither arbitrary resources nor manifests. The `jar` command explicitly merges application classes and resources:

```text
jar --create --file mlib/deploy.app.jar \
    --main-class deploy.app.Main \
    --module-version 41.0 \
    -C mods/deploy.app . \
    -C resources/deploy.app .
```

The resulting archive contains:

```text
META-INF/MANIFEST.MF
module-info.class
deploy/app/Main.class
deploy/app/ReleaseMetadata.class
deploy/app/release.properties
```

The class reads its package-relative resource:

```java
try (InputStream input = ReleaseMetadata.class.getResourceAsStream(
        "release.properties")) {
    if (input == null) {
        throw new IllegalStateException("Missing release.properties");
    }
    properties.load(input);
}
```

A build can compile perfectly and still package a broken application by omitting that non-code file. Artifact execution is therefore part of validation.

## Reading the Example

Follow one release through transformations:

1. Read each descriptor and draw direct and transitive readability edges.
2. Read `OrderSnapshot`, `ShippingPlanner`, and `Main` in dependency order.
3. Read `ReleaseMetadata` and locate the resource outside the source tree.
4. Predict the exploded output paths created by `javac -d`.
5. Read each `jar` command and account for every archive entry.
6. Compare the tracked legacy manifest with the generated modular manifests.
7. Compare `java -jar` with `java --module-path ... -m`.
8. Compare `jdeps` reports with descriptor declarations.
9. Inspect the JMOD and explain why `java` cannot launch it.
10. Inspect the linked image and prove its launcher uses the image's own runtime.

At every stage ask:

- What is the input artifact?
- What does this tool add, preserve, infer, or discard?
- Which metadata chooses the entry point and dependency search path?
- What command verifies the output rather than merely creating it?

## Step-by-Step Execution Trace

### 1. Source Compilation

`javac --module-source-path src` interprets the immediate source directories as module names. It reads descriptors before type-checking cross-module references.

`requires shipping.rules` makes that module readable to `deploy.app`. The transitive edge then makes `order.api` readable to the application. Export directives still control which packages are ordinary API.

### 2. Exploded Module Output

`-d mods` produces:

```text
mods/order.api/module-info.class
mods/order.api/release/order/OrderSnapshot.class
mods/shipping.rules/module-info.class
mods/shipping.rules/release/shipping/ShippingPlanner.class
mods/deploy.app/module-info.class
mods/deploy.app/deploy/app/Main.class
```

An exploded module is runnable on the module path, but the application resource must also be placed in the corresponding package directory.

### 3. Modular JAR Creation

`jar -C directory .` changes the archive tool's input directory before adding entries. It prevents an unwanted prefix such as `mods/deploy.app/` from appearing inside the JAR.

`module-info.class` at the archive root makes the JAR explicitly modular. `--module-version 41.0` records a descriptive module version. JPMS resolution does not automatically choose the highest version.

`--main-class deploy.app.Main` records the module main class, allowing `-m deploy.app` without `/deploy.app.Main`.

### 4. Resource Packaging

The second `-C` adds `release.properties` at `deploy/app/release.properties`. Package-relative lookup succeeds in both the modular JAR and linked image.

Resources do not become Java packages or exported API merely because paths resemble package names. Module resource encapsulation still matters for access from other modules.

### 5. Legacy JAR Creation

The legacy source compiles without `module-info.java`. Its tracked manifest declares:

```text
Manifest-Version: 1.0
Main-Class: legacy.report.Main
Automatic-Module-Name: legacy.report
```

`java -jar` reads `Main-Class` and launches with class-path semantics. On the module path, the same archive becomes automatic and uses the stable `legacy.report` name.

### 6. Modular Launch

`java --module-path mlib -m deploy.app` searches the dedicated module-library directory, resolves the application's descriptor graph, and launches the recorded module main class.

The current directory also contains `legacy-report.jar`, but it is not a root or required dependency. Observable does not mean resolved.

### 7. Dependency Analysis

`jdeps` reads class-file references and descriptors. `--list-deps` lists analyzed module dependencies. `--print-module-deps` emits a reduced comma-separated root set intended for tools such as `jlink`.

In this graph, the reduced output can be:

```text
java.base,shipping.rules
```

That does not claim `order.api` or `java.logging` can be deleted. Module resolution follows the descriptor graph from those roots.

### 8. JMOD Creation

`jmod create` packages `shipping.rules` classes and its descriptor. `jmod describe` reads module metadata; `jmod list` shows sectioned entries such as `classes/module-info.class`.

A JMOD can also contain native libraries, commands, configuration, legal notices, headers, and manual pages. It is an input format for linking, not a runtime class-path or module-path artifact for `java`.

### 9. Runtime Linking

`jlink` starts from `deploy.app`, resolves all required application and JDK modules, applies selected plugins, and writes a runtime image.

The image contains `deploy.app`, `shipping.rules`, `order.api`, `java.logging`, and `java.base`. It does not contain every JDK module.

### 10. Image Launch

The generated `order-release` launcher starts `deploy.app` using the runtime inside `image`. The application reports fewer boot-layer modules than it did on a full JDK because linking froze a smaller resolved graph.

`image/bin/java --list-modules` verifies content directly. Successful linking alone does not prove the resource or entry point works, so the launcher must also be run.

## Compilation Layouts

### Class Path

Class-path compilation treats all classes as members of the unnamed module:

```text
javac -d classes source/path/Main.java
java -cp classes package.name.Main
```

Package declarations still determine output directories. The class path is an ordered search path for classes and resources; duplicate names can be shadowed by earlier entries.

### Module Source Path

Module compilation understands module roots and descriptors:

```text
javac --module-source-path src -d mods -m first.module,second.module
```

The module path is a path of modular artifacts or directories containing them. Resolution rejects conflicts such as two observable modules with the same name in one configuration.

### Upgrade and Patch Paths

`--upgrade-module-path` can replace upgradeable modules in the runtime image. `--patch-module m=path` augments or overrides content in one module for testing or migration. Neither is ordinary dependency declaration, and neither should hide a malformed release layout.

## JAR Anatomy

A JAR uses ZIP structure with conventions. Typical entries include:

```text
META-INF/MANIFEST.MF
module-info.class
com/example/Feature.class
com/example/messages.properties
```

Entry names use forward slashes regardless of the host platform. Class entry paths must match binary package names.

Common operations are:

| Operation | Long-form command |
| --- | --- |
| Create | `jar --create --file app.jar ...` |
| List | `jar --list --file app.jar` |
| Extract | `jar --extract --file app.jar` |
| Update | `jar --update --file app.jar ...` |
| Describe module | `jar --describe-module --file app.jar` |
| Validate | `jar --validate --file app.jar` |

Extraction writes archive entries into the current directory. Inspect entry names first and extract into a disposable directory.

Updating an archive can leave stale classes no longer produced by compilation. Rebuilding an artifact from a clean directory is usually safer and more reproducible.

## Manifest Mechanics

The manifest is line-oriented metadata. The main section begins with `Manifest-Version`; named sections begin with `Name`.

Important attributes include:

| Attribute | Purpose |
| --- | --- |
| `Main-Class` | Entry point for `java -jar`. |
| `Class-Path` | Space-separated relative dependency URLs for executable JAR launch. |
| `Automatic-Module-Name` | Stable automatic-module name. |
| `Multi-Release: true` | Enables versioned class/resource lookup. |
| `Implementation-Version` | Descriptive implementation metadata. |
| `Sealed` | Applies JAR package sealing rules. |

The manifest must end correctly, including a final line terminator. Long physical lines use continuation syntax beginning with one space. Let `jar` merge manifests rather than treating formatting casually.

`java -jar app.jar` makes that JAR the launch source and uses its manifest `Class-Path` for dependencies. A separately supplied ordinary `-cp` does not supplement the executable JAR in the expected way; put dependencies in the manifest, use a launcher script, or use an explicit class-path launch.

The module main class and module version are also represented in module metadata for an explicit modular JAR. Do not assume every manifest attribute changes module resolution.

## Executable and Modular JARs

A JAR can be both explicitly modular and executable. Launch mode decides which metadata model is used:

```text
java --module-path mlib -m deploy.app
java -jar mlib/deploy.app.jar
```

The first performs named-module resolution. The second is an executable-JAR launch with class-path-style semantics. A modular application's dependencies are not automatically found beside it during `java -jar`; dependency location still needs a suitable launch arrangement.

For a multi-JAR modular application, prefer module-path launch or a linked image rather than implying the application JAR contains its dependency modules.

## Multi-Release JARs

A multi-release JAR can provide version-specific alternatives under:

```text
META-INF/versions/17/com/example/Feature.class
META-INF/versions/21/com/example/Feature.class
```

The root contains the baseline implementation. `Multi-Release: true` activates runtime selection of the highest versioned entry not exceeding the current feature version.

Versioned entries must preserve compatible public behavior. Public or protected classes in versioned areas are constrained so the archive does not become a different API accidentally. Multi-release JARs solve targeted runtime compatibility, not arbitrary distribution versioning.

Use `jar --validate` and supply `--multi-release` to tools such as `jdeps` when analyzing a specific view.

## Resources and Reproducibility

Compilation does not copy properties, templates, certificates, or service configuration files. A packaging pipeline must include them and test lookups from the packaged artifact.

Reproducible archives avoid accidental inputs, unstable timestamps where tooling supports normalization, environment-specific paths, and non-deterministic file order. The same source revision and toolchain should produce explainable artifact differences.

Never package secrets merely because the JAR is compressed. JAR contents are readily listed and extracted.

## Module Metadata in JARs

`jar --describe-module` distinguishes explicit and automatic modules.

For `deploy.app.jar`, it reports the compiled descriptor, main class, and module version. For `legacy-report.jar`, it reports a derived automatic descriptor and the stable name from `Automatic-Module-Name`.

Module versions are descriptive. Standard JPMS resolution does not compare semantic versions and select the newest implementation. Deployment layout must avoid ambiguous duplicates.

Packages listed as `contains` are concealed packages, not exports.

## Automatic Modules

A non-modular JAR on the module path becomes an automatic module.

Its name is chosen in this order:

1. `Automatic-Module-Name` from the manifest.
2. Otherwise, a name derived from the filename by removing version-like suffixes and normalizing punctuation.

Filename derivation is fragile. Renaming `legacy-report-1.0.jar` can alter the module name and break descriptors that require it.

Automatic modules export all packages and read all modules in the resolved graph, including migration access associated with unnamed code. This permissiveness is a bridge, not strong encapsulation.

An explicit module can require an automatic module by name. `jlink` cannot link automatic modules because they have no stable explicit descriptor graph suitable for image construction.

## The Unnamed Module

Every class loader has an unnamed module containing its class-path classes. Unnamed modules read all observable named modules, but named explicit modules cannot declare `requires` on an unnamed module.

This asymmetry shapes migration. A class-path application can often consume newly modularized libraries. An explicitly modular application cannot directly depend on a library left only on the class path.

Unnamed-module packages are effectively exported for ordinary class-path compatibility, but they do not gain a name that descriptors can require.

## Migration Strategies

### Bottom-Up Migration

Modularize dependencies before the application:

```text
named libraries -> class-path application in unnamed module
```

The unnamed application reads named libraries. This approach establishes strong library boundaries early, but third-party dependencies may delay progress.

### Top-Down Migration

Modularize the application while dependencies become automatic modules:

```text
named application -> automatic dependency modules
```

This creates an explicit application descriptor sooner, but automatic dependencies remain broadly readable and exported.

### Preparation Checklist

1. Use `jdeps` to inventory dependencies and JDK-internal APIs.
2. Eliminate split packages across intended named modules.
3. Stabilize automatic module names.
4. Break cyclic module dependencies by redesigning ownership.
5. Modularize in an order compatible with named-to-unnamed restrictions.
6. Replace automatic modules with explicit descriptors over time.
7. Test reflection, resources, and service discovery under strong encapsulation.
8. Link only after the complete graph is explicit.

`--add-reads`, `--add-exports`, and `--add-opens` can support diagnostics and temporary migration. Record and remove them rather than turning command-line exceptions into invisible architecture.

## Split Packages and Cycles

Two resolved named modules cannot define the same package. Class-path projects that spread one package across JARs must reorganize ownership before explicit modularization.

Module readability graphs should also avoid cycles. A cycle often indicates misplaced shared contracts. Extract a smaller API module or reverse the dependency through a service boundary.

## Dependency Analysis with jdeps

`jdeps` performs static analysis of class-file references. It cannot prove every reflective string lookup, native dependency, dynamically generated class, or runtime service choice.

Useful modes include:

| Option | Purpose |
| --- | --- |
| `--list-deps` | List module dependencies found for analysis roots. |
| `--print-module-deps` | Print a reduced comma-separated module root set. |
| `--jdk-internals` | Find unsupported JDK-internal API use. |
| `--recursive` | Recursively traverse dependencies. |
| `-s` | Print dependency summaries. |
| `--class-path` | Supply class-path dependencies. |
| `--module-path` | Supply module-path dependencies. |
| `--multi-release n` | Select a multi-release JAR view. |
| `--generate-module-info` | Suggest descriptors for non-modular JARs. |

Generated descriptors are starting points. Static analysis cannot infer reflective access, intended exports, qualified openings, or service semantics completely. Review generated output.

Compare `jdeps` output with descriptors. A descriptor can declare a dependency that bytecode barely uses, and static bytecode can reveal references that architecture did not intend.

## JMOD Files

JMOD sections can contain:

```text
classes/
bin/
conf/
include/
legal/
lib/
man/
```

`jmod create` accepts corresponding options such as `--class-path`, `--cmds`, `--config`, `--libs`, and `--legal-notices`.

Main operations are `create`, `list`, `describe`, `extract`, and `hash`. Hashes can record expected hashes of selected dependences and help detect replacement in tightly controlled graphs.

JMODs may contain native and platform-specific material, so they are unsuitable as general application library exchange artifacts. The Java launcher does not accept them for execution. Use modular JARs for ordinary application modules and JMODs where linking inputs need richer sections.

## Runtime Images with jlink

`jlink` consumes explicit modules from JARs, JMODs, and the JDK's module set. It resolves from `--add-modules` roots and writes a self-contained runtime layout.

Important options include:

| Option | Effect |
| --- | --- |
| `--add-modules` | Select root modules. |
| `--module-path` | Locate application, library, and JDK modules. |
| `--launcher` | Create a named platform launcher. |
| `--bind-services` | Resolve service providers and their dependencies. |
| `--strip-debug` | Remove debug information. |
| `--compress` | Compress image resources. |
| `--no-header-files` | Exclude native headers. |
| `--no-man-pages` | Exclude manual pages. |
| `--limit-modules` | Restrict the observable module universe. |

The output directory must not already exist. Link from clean, verified modular artifacts.

If an application uses `ServiceLoader`, `--bind-services` can include observable providers. Verify the image because service availability depends on roots, descriptors, and the linking configuration.

An image is platform-specific. Build and test it for each target operating system and architecture. Do not build on one platform and assume the output is a universal archive.

## Runtime Image Contents

A linked image commonly contains:

```text
bin/
conf/
legal/
lib/
release
```

It includes `java` because `java.base` is fundamental. It does not include development tools such as `javac` unless modules such as `jdk.compiler` are deliberately linked.

A runtime image is not a full JDK by default. Its purpose is to run a selected graph with fewer unused modules and a controlled runtime version.

Do not calculate security from image size alone. Smaller images reduce unused surface, but patching, configuration, permissions, signatures, and dependency provenance remain operational responsibilities.

## jpackage and Native Distribution

`jpackage` creates platform-specific application images and native packages. It can consume modular or class-path applications and can use a custom runtime image.

Typical outputs depend on the host platform and available native packaging tools. A command that creates an MSI on Windows does not create a macOS PKG or Linux DEB.

Common concepts include:

| Option | Purpose |
| --- | --- |
| `--type app-image` | Create an unpackaged application directory. |
| `--runtime-image` | Reuse a linked runtime. |
| `--module` | Name a modular entry point. |
| `--main-jar` / `--main-class` | Name a class-path entry point. |
| `--name` | Set the application name. |
| `--app-version` | Set package-facing version metadata. |
| `--icon` | Supply a platform-appropriate icon. |

`jpackage` does not compile source or repair descriptors. The input application and runtime must already be correct. Validate an application image before producing an installer around it.

## Signing and Integrity

`jarsigner` signs JAR entries using keys managed through Java security tooling such as `keytool`. Verification checks signatures and certificate chains; it does not certify that application behavior is trustworthy.

Updating a signed JAR can invalidate or partially alter signature coverage. Sign final reproducible artifacts, verify them in release automation, protect private keys outside source control, and define certificate renewal procedures.

Module hashes, JAR signatures, checksums, and transport security answer different integrity questions. Choose controls for the actual distribution threat model.

## Comparison Tables

### Artifact Roles

| Artifact | Contains | Launcher input | Portable across platforms |
| --- | --- | --- | --- |
| Class directory | Classes/resources | Class path or module path | Usually, for compatible Java runtimes. |
| JAR | Classes/resources/metadata | `java` | Usually, for compatible runtimes. |
| JMOD | Module plus optional native sections | `jlink`, not `java` | Not necessarily. |
| Runtime image | Runtime plus resolved modules | Included launcher | No. |
| Native installer | Application/runtime/install metadata | Platform installer | No. |

### Launch Modes

| Command shape | Dependency model | Entry point source |
| --- | --- | --- |
| `java -cp ... p.Main` | Class path / unnamed module | Command line |
| `java -jar app.jar` | Executable JAR / manifest class path | `Main-Class` |
| `java -p ... -m m/p.Main` | Named modules | Command line |
| `java -p ... -m m` | Named modules | Module main-class metadata |
| Image launcher | Frozen image graph | `jlink --launcher` metadata |

### Module Kinds

| Kind | Name | Exports | Readability |
| --- | --- | --- | --- |
| Explicit | Descriptor | Declared exports | Declared requires plus mandated rules. |
| Automatic | Manifest or filename | All packages | Broad migration readability. |
| Unnamed | No declarable name | Class-path compatibility | Reads all observable named modules. |

### Tool Ownership

| Tool | Primary responsibility |
| --- | --- |
| `javac` | Compile source to class files. |
| `jar` | Create and inspect JAR archives. |
| `jdeps` | Analyze class and module dependencies. |
| `jmod` | Create and inspect rich linking modules. |
| `jlink` | Assemble a runtime image. |
| `jpackage` | Create platform application images/installers. |
| `jarsigner` | Sign and verify JAR entries. |

## Boundary and Failure Cases

### Resource Omitted

Compilation and JAR creation succeed, but `ReleaseMetadata.load()` fails because the packaging command included classes only.

### Wrong `-C` Root

The archive contains `mods/deploy.app/deploy/app/Main.class` instead of `deploy/app/Main.class`. The launcher cannot find the binary name.

### Missing Main Class

`java -jar` reports no main manifest attribute, or module launch without `/Main` fails because no module main class was recorded.

### Main Class Has Wrong Signature

The class exists but lacks `public static void main(String[])`. Launch fails after artifact discovery.

### Class Path Used for Modules

Explicit module JARs placed only on the class path lose named-module resolution for that launch. Descriptor boundaries are not applied as intended.

### Module Path Used for Legacy JAR

The JAR becomes automatic. Its package exposure and readability differ from class-path behavior.

### Filename-Derived Name Changes

Renaming a non-modular JAR changes its derived module name. A requiring descriptor no longer resolves.

### Duplicate Module Names

Two observable artifacts claim one module name. Resolution or tooling rejects ambiguity rather than selecting the newest version.

### Split Package

Two resolved named modules contain the same package. The configuration is invalid even when class-path ordering previously hid the collision.

### Missing Transitive Modifier

An exported shipping API exposes `OrderSnapshot`, but downstream consumers do not read `order.api`. They cannot compile against that signature without another readability edge.

### Static Analysis Misses Reflection

`jdeps` does not see a class name assembled from configuration and loaded reflectively. The linked image omits a needed module unless roots or service binding include it.

### Automatic Module Passed to jlink

Linking fails because automatic modules are not accepted as stable image modules. Migrate the dependency to an explicit descriptor.

### Existing Image Directory

`jlink` refuses to overwrite its output. Remove the previous generated image intentionally and relink.

### Full-JDK Assumption

Code dynamically reaches an unlinked JDK module. It worked on a development JDK but fails in the reduced image.

### Development Tool Assumption

An application invokes `javac`, but the runtime image does not contain `jdk.compiler` or the compiler launcher.

### Cross-Platform Assumption

An image built for one operating system or architecture is copied to another and cannot run.

### Stale Updated JAR

`jar --update` leaves a removed class in the artifact. Clean reconstruction would have omitted it.

### Secret Packaged as Resource

A credential is included in the JAR and is trivially extracted. Compression is not secrecy.

### Unreviewed Generated Descriptor

`jdeps --generate-module-info` suggests a descriptor that lacks intended exports, reflection openings, or service directives. Treat suggestions as analysis, not design authority.

## Exam-Level Combinations

### Executable Is Not Necessarily Modular

`Main-Class` makes `java -jar` possible. It does not create `module-info.class`. A JAR can be executable, modular, both, or neither.

### Automatic Is Not Explicit

A non-modular JAR gains a name only when placed on the module path. It still lacks an explicit descriptor and cannot be linked by `jlink`.

### Module Version Is Not Selection

Recording `@41.0` aids inspection. JPMS does not scan duplicate versions and choose the largest semantic version.

### Transitive Readability Is Not Repackaging

`requires transitive order.api` lets downstream readers access exported order API. It does not copy order classes into `shipping.rules.jar`.

### jdeps Is Not Resolution

`jdeps` statically analyzes class files. The launcher and `jlink` resolve descriptors and roots. Reduced dependency output can omit modules reached from another printed root.

### jlink Is Not Compilation

`jlink` consumes compiled explicit modules. It does not compile source, invent descriptors, or accept an arbitrary class-path application as a root.

### Image Java Is Not a Full JDK

The linked image can run the application while lacking `javac`, `jar`, and unrelated JDK modules.

### Manifest Class-Path Is Not Module Path

The manifest `Class-Path` supports executable-JAR class-path dependencies. It does not declare JPMS `requires` edges.

### Observable Is Not Resolved

An automatic JAR may sit beside modular artifacts on the module path but remain outside the graph because no root or dependency reaches it.

### Static Requires and Linking

`requires static` makes a dependency optional at runtime. If code reaches behavior needing that module, deployment must still make it observable and resolved appropriately.

## Practical Design Tradeoffs

### Thin JARs or One Bundled Artifact

Separate modular JARs preserve ownership and descriptors. Bundled class-path artifacts simplify copying but can merge packages, resources, signatures, and service files incorrectly. Use tooling designed for the chosen model.

### JAR Distribution or Runtime Image

JARs are compact and broadly portable but require a compatible runtime. Images pin the runtime and module graph but are larger and platform-specific.

### Automatic Modules or Delayed Modularization

Automatic modules permit top-down progress but expose every package. Keeping an application unnamed permits bottom-up progress but postpones an explicit application boundary.

### Resource Conventions or Generated Configuration

Plain resources are easy to inspect and override in a build. Generated configuration can validate earlier but introduces another generation stage. In both cases, test packaged lookup.

### Minimal Image or Operational Tools

Aggressive reduction saves space. Diagnostics, locale data, management modules, cryptographic providers, or service implementations may be operational requirements. Measure and test production workflows, not only startup.

### Build-Time Linking or Install-Time Runtime

Linking during release yields a tested runtime artifact. Depending on a machine-installed Java reduces artifact size but increases environmental variance.

### Native Installer or Portable Archive

Installers integrate menus, file associations, upgrades, and uninstall behavior. Archives are simpler and easier to inspect. Target-user operations should decide.

### Update In Place or Rebuild Cleanly

Updating can be fast for local experiments. Clean rebuilds avoid stale entries and support reproducibility, signing, and reliable provenance.

## Quiz

1. Which artifact is explicitly modular?

   - [ ] A. Any archive with `Main-Class`
   - [ ] B. A JAR containing `module-info.class`
   - [ ] C. Every ZIP file on the class path
   - [ ] D. Every runtime image launcher

<details>
<summary>Show answer</summary>

B. The compiled descriptor makes a JAR an explicit module.

[Read more](#jar-anatomy)

</details>

<br>

2. What does `jar -C mods/deploy.app .` accomplish?

   - [ ] A. It compiles source in that directory.
   - [ ] B. It changes the input root before adding entries.
   - [ ] C. It creates a module readability edge.
   - [ ] D. It compresses only C source files.

<details>
<summary>Show answer</summary>

B. Entries are added relative to the selected directory, preserving correct package paths.

[Read more](#jar-anatomy)

</details>

<br>

3. Choose two. Which statements about `legacy-report.jar` are correct?

   - [ ] A. `java -jar` uses its `Main-Class`.
   - [ ] B. On the module path it uses its `Automatic-Module-Name`.
   - [ ] C. It contains an explicit module descriptor.
   - [ ] D. `jlink` treats it as an explicit linkable module.

<details>
<summary>Show answer</summary>

A and B. Its manifest supports executable and automatic-module use, but it has no explicit descriptor.

[Read more](#automatic-modules)

</details>

<br>

4. Why can `deploy.app` compile references to `OrderSnapshot` without `requires order.api`?

   - [ ] A. Every module reads every application module.
   - [ ] B. `shipping.rules` uses `requires transitive order.api`.
   - [ ] C. JAR packaging copies order classes into the application.
   - [ ] D. `java.logging` exports order types.

<details>
<summary>Show answer</summary>

B. Transitive requires propagates readability to modules that require `shipping.rules`.

[Read more](#module-metadata-in-jars)

</details>

<br>

5. Which tool reports static class and module dependencies?

   - [ ] A. `jdeps`
   - [ ] B. `jlink`
   - [ ] C. `jpackage`
   - [ ] D. `keytool`

<details>
<summary>Show answer</summary>

A. `jdeps` analyzes compiled dependencies; it does not build the runtime image.

[Read more](#dependency-analysis-with-jdeps)

</details>

<br>

6. Why might `--print-module-deps` omit `order.api` from its text while a correct image still includes it?

   - [ ] A. The command prints reduced roots, and resolution follows dependencies from those roots.
   - [ ] B. `order.api` is copied into `java.base`.
   - [ ] C. Module versions hide dependency names.
   - [ ] D. `jlink` ignores descriptors.

<details>
<summary>Show answer</summary>

A. Reduced output is sufficient to reproduce the closure; it is not a flat inventory of every resolved module.

[Read more](#dependency-analysis-with-jdeps)

</details>

<br>

7. Which statement about JMOD files is correct?

   - [ ] A. `java -jar library.jmod` is the standard launch form.
   - [ ] B. They can contain classes and native sections for linking.
   - [ ] C. They are source files consumed by `javac`.
   - [ ] D. They are platform-neutral executable JARs.

<details>
<summary>Show answer</summary>

B. JMODs are rich linking inputs and are not accepted by the Java launcher.

[Read more](#jmod-files)

</details>

<br>

8. Choose two. Which properties describe a `jlink` runtime image?

   - [ ] A. It contains the resolved modules selected from roots.
   - [ ] B. It is platform-specific.
   - [ ] C. It always includes every JDK development tool.
   - [ ] D. It can directly link arbitrary source files.

<details>
<summary>Show answer</summary>

A and B. Linking assembles a selected compiled graph for a target platform.

[Read more](#runtime-images-with-jlink)

</details>

<br>

9. A properties file works from source tooling but is missing from the JAR. What is the root cause?

   - [ ] A. `javac` does not automatically package arbitrary resources.
   - [ ] B. Properties require `java.sql`.
   - [ ] C. JPMS deletes every non-class entry.
   - [ ] D. Records cannot read resources.

<details>
<summary>Show answer</summary>

A. Resource inclusion is a packaging responsibility and must be verified from the artifact.

[Read more](#resources-and-reproducibility)

</details>

<br>

10. What is the safest interpretation of `jdeps --generate-module-info` output?

   - [ ] A. A complete architectural design that needs no review
   - [ ] B. A starting suggestion based on static analysis
   - [ ] C. A signed production descriptor
   - [ ] D. A runtime image

<details>
<summary>Show answer</summary>

B. Static analysis cannot infer all exports, reflection, services, and design intent.

[Read more](#dependency-analysis-with-jdeps)

</details>

## Debugging

Debug from earlier artifacts toward later ones. Do not relink repeatedly when the JAR is already wrong.

1. **Compilation:** Confirm package paths, source roots, release level, descriptors, readability, and exports.
2. **Exploded output:** Check that each module directory contains `module-info.class` and expected class paths.
3. **Resource staging:** Verify every non-code file at the exact package-relative path used by lookup.
4. **JAR entries:** Run `jar --list`; look for wrong directory prefixes, stale classes, missing resources, and duplicate metadata.
5. **Manifest:** Inspect `META-INF/MANIFEST.MF`; verify final formatting, entry point, class path, and automatic module name.
6. **Module descriptor:** Run `jar --describe-module`; distinguish explicit from automatic output and inspect main class/version.
7. **Launch mode:** State whether the command uses class path, executable-JAR semantics, module path, or an image launcher.
8. **Dependencies:** Use `jdeps --list-deps`, `--print-module-deps`, and `--jdk-internals`; remember static-analysis limits.
9. **Resolution:** Use `java --show-module-resolution` before blaming business code.
10. **JMOD:** Use `jmod describe` and `jmod list`; do not try to launch it.
11. **Image:** Use the image's own `java --list-modules`, then run its generated launcher and exercise resource-dependent paths.
12. **Platform:** Confirm operating system, architecture, filesystem permissions, and native packaging prerequisites.

Useful controlled failures:

- Omit `-C resources/deploy.app .`; the JAR builds but application resource loading fails.
- Remove `--main-class`; `-m deploy.app/deploy.app.Main` works, but `-m deploy.app` lacks its recorded entry point.
- Put only `mlib/deploy.app.jar` on the module path; resolution reports the missing `shipping.rules` module.
- Rename a JAR whose automatic name comes only from its filename; inspect the changed derived name.
- Try to link `legacy.report`; `jlink` rejects the automatic module.
- Run the full-JDK and image launchers and compare boot-layer module counts.

Treat each failure as evidence about one stage. Preserve the first relevant diagnostic before changing commands.

## Practice Lab

Create a release candidate without changing the business output.

1. Add a fourth explicit module, `promotion.rules`, required by `deploy.app`. Package it separately and prove `jdeps` and the image include it.
2. Add `promotion.properties` as a module resource. First omit it intentionally, record the packaged-runtime failure, then repair the `jar` command.
3. Record module version `41.1` and implementation version `41.1`. Inspect where each appears and explain why neither selects the newest duplicate automatically.
4. Create a second legacy JAR without `Automatic-Module-Name`. Inspect its derived name, rename the file, and inspect again.
5. Run `jdeps --generate-module-info` on that legacy JAR. Review the suggestion, then write an intentional descriptor with only required exports.
6. Prove the automatic JAR launches on the module path but cannot become a `jlink` root. Replace it with the explicit modular version and link successfully.
7. Build two images: a diagnostic image and a compressed release image. Compare module inventories and sizes without assuming the same byte counts on every platform.
8. Use the release image's `java`, not the system JDK, for all final verification.
9. If native packaging prerequisites are available on the current platform, create a `jpackage --type app-image` from the verified runtime and test it before considering an installer.
10. Produce a release inventory listing every source input, class directory, JAR entry point, module descriptor, resource, dependency report, image module, and verification command.

Finish with a transformation diagram:

```text
source + resources
       |
       v javac
exploded modules
       |
       v jar
versioned modular JARs -----> jdeps reports
       |
       +--------------------> jmod inspection artifact
       |
       v jlink
platform runtime image
       |
       v optional jpackage
application image or native installer
```

For each arrow, state what is transformed, what metadata is added, and how the resulting artifact is executed or inspected.