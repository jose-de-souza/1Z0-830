# Introduction

Welcome to a serious journey through Java 21 and the Oracle Java SE 21 Developer Professional exam, `1Z0-830`. This course is not a collection of disconnected syntax notes. It is a complete path from your first small Java program to the design, construction, testing, and operation of a full-stack Ecommerce application.

## Who Is This Course For?

This course is for anyone interested in becoming the best Java programmer they can be. A beginner can start with installation and a gentle tour of the language, then build knowledge one deliberate step at a time. A seasoned developer can use the same material to close subtle language gaps, sharpen exam judgment, revisit the Java 21 platform in depth, and investigate how production frameworks work beneath their annotations.

Beginners and seasoned developers alike will find this course fascinating because it does not stop at telling you what Java features do. It asks you to read them, type them, run them, break them, repair them, explain them, and finally combine them into real software.

## Learning Resources

Every resource has a specific job:

- **Clear theory explanations** introduce each subject directly and establish the rules you need before confronting details and edge cases.
- **First mental models** give you a compact way to reason about a feature before adding formal terminology.
- **Glossaries** define the vocabulary of each subject so that unfamiliar words never remain vague obstacles.
- **Runnable code examples** turn language rules into visible behavior. You compile and run real Java 21 instead of merely reading fragments.
- **Clear code explanations** walk through important statements, decisions, object relationships, and execution flow so that you understand why the program behaves as it does.
- **Exam traps** expose easily confused rules, compiler errors, runtime failures, and misleading assumptions that appear in professional-certification questions.
- **Quizzes** make you retrieve and apply what you learned instead of mistaking recognition for mastery. Unit 01 is a practical first tour; the later teaching units add formal quizzes.
- **Debugging guides** teach you to diagnose compiler messages, incorrect output, exceptions, and faulty reasoning systematically.
- **Coding challenges and practice labs** require you to change or extend the programs independently. This is where borrowed understanding becomes your own skill.
- **Independent run instructions** show the exact terminal commands needed to compile, execute, test, and inspect each unit without an IDE hiding the process.
- **Diagrams and worked examples** make object relationships, module boundaries, stream pipelines, concurrency, persistence, and application architecture easier to see and trace.
- **Objective coverage** maps the official `1Z0-830` topics to the units that teach them, giving you a precise revision route.

And then there is the mock exam. [Unit 42](42-exam-conventions-and-objective-drills/unit-42.md) is a full 50-question, 120-minute Java SE 21 Professional exam simulation, complete with strict sitting instructions and a separate answer guide. This is not a decorative final quiz. It is your dress rehearsal: a demanding opportunity to practice time management, expose weak objectives, distinguish knowledge from guessing, and experience sustained exam pressure before the real appointment. Take it seriously, complete it in one uninterrupted sitting, and study every answer explanation afterward, including the questions you answered correctly by chance.

## The Ecommerce Journey

Throughout the course, Ecommerce-flavored examples give isolated Java features a recognizable business context. Concepts that begin as values, classes, collections, exceptions, streams, modules, concurrency, annotations, and persistence decisions eventually meet in [Unit 43](43-jdbc-and-transactions/unit-43.md).

Unit 43 is the payoff: a complete, database-backed, full-stack Ecommerce application with a dashboard, catalog, customer registry, checkout workflow, sales interface, and order history. It includes a Java backend, HTTP and JSON APIs, H2, JDBC transactions, relational mapping, SQL exercises, integration tests, and a multi-page HTML, CSS, and JavaScript frontend. You do not merely discuss architecture. You build it, run it, inspect it, and follow data from a browser interaction through business rules and transactions into a relational database.

This is not a disposable toy application assembled to make a screenshot. It is the moment when the language becomes a system and dozens of ideas finally lock together. If you have ever wondered how a framework finds components, injects dependencies, opens a transaction, maps an object, dispatches a request, or turns an annotation into behavior, this is where that curiosity is rewarded. Completing this application means you have crossed an important line: you have not only used Java features, you have made them cooperate in a substantial piece of software.

You will learn everything about annotations and reflection, the secret sauce behind famous frameworks such as Spring Boot and Hibernate. And, by the way, you will implement your own mini Spring Boot and your own mini Hibernate-style JPA. The course builds `springboot-mini.jar` and `jpa-mini.jar` from source, then compiles Ecommerce against those libraries through their public APIs.

That is one of the most appealing parts of this work, even for seasoned developers. Instead of treating `@Autowired`, `@Transactional`, controller mappings, entity annotations, repositories, and relationships as framework magic, you will see how reflection discovers metadata, dependency injection assembles objects, dynamic proxies create transaction boundaries, request dispatch connects HTTP routes to methods, and persistence metadata becomes SQL. The machinery becomes readable Java. Once you have built a focused version yourself, Spring Boot and Hibernate stop looking mysterious and start looking like understandable engineering.

## How to use the **Runnable code examples**

The method is intentionally strict because fluency is built through active recall and physical practice, not passive recognition.

1. On Windows, use **Notepad++** and the terminal. On Linux and macOS, use **vi** or **gedit** and the terminal.
2. Do not use IntelliJ IDEA, Eclipse, VS Code, or any other IDE while studying this course. No IDE is allowed.
3. Read each provided example, then reproduce it in a separate practice directory. Do not copy and paste the source files.
4. Literally copy every example by typing it yourself, character by character, while referring to the provided source.
5. Compile what you typed. When you make typos, read the compiler messages, find the mistakes, and correct them. That correction loop is part of the lesson.
6. Compile, run, test, and inspect everything from the terminal. Learn what `javac`, `java`, `jar`, and the operating system are actually doing.
7. Keep a dedicated study journal. Write definitions, summaries, predictions, errors, corrections, quiz answers, and lessons learned by hand.

This is how programmers learned before tools tried to anticipate every keystroke, and it remains one of the strongest ways to make syntax, commands, diagnostics, and program structure stay with you for good.

The complete source is your model. Read it and manually transcribe each example into your own practice file. Compile your transcription, correct every error, run it, and then compare it carefully with the provided source to make sure you typed it correctly. Manual typing is the work: it makes you notice every keyword, symbol, name, and structural detail that copying and pasting would hide.

## How to Study the Theory explained using the German Academic Study Model?

A high-impact condensed guide for mastering textbooks, academic handouts, and university courses.

**The Golden Rule of High-Efficiency Learning:** Passively sitting through lectures or skimming a textbook chapter once produces less than 20% retention. Real learning occurs outside the classroom through structured, autonomous engagement with the material.

### 1. The 6-Step Workflow to Master Any Academic Subject

#### 1 Meticulous Table of Contents (Index) Analysis

Build a cognitive map before reading. Identify familiar topics (e.g., basic algebra) versus completely new concepts (e.g., integral calculus) to anchor the discipline in your brain.

#### 2 Mandatory Reading of Preface & Introduction

Identify essential prerequisites (if foundational gaps exist, review them first) and the author's specific instructions on how to use and navigate the course material.

#### 3 The 3-Pass Chapter Reading Technique

Do not attempt to read, underline, and take notes in a single pass. Follow the 3-layer method:

| Pass | How to Execute | Objective |
| --- | --- | --- |
| Pass 1: Visual Scan | Rapidly flip through all chapter pages (1–2 mins), observing headings and figures. | Eliminate intimidation and create visual anchor points. |
| Pass 2: Flow Read | Read from start to finish without pausing, highlighting, or using dictionaries. | Grasp the overarching narrative and the author's logic flow. |
| Pass 3: Analytical Read | Deep, attentive re-reading. Highlight key sentences and write pencil margin notes. | Deep conceptual encoding and mastery of technical details. |

#### 4 Dedicated Study Journal: Definitions vs. Concepts

- **Formal definitions:** Copy word-for-word by hand into your journal (the physical act of writing enhances memory encoding).
- **Undefined concepts:** Research standalone technical terms in dictionaries/online and record explanations in your notebook.

#### 5 Active Study of Worked Examples, Graphs & Diagrams

Carefully analyze line-by-line calculations in worked examples and scrutinize chart axes/diagrams—they bridge theoretical principles to practical applications.

#### 6 Synthesis, Exercises & Self-Questioning Engine

- Write a concise, standalone summary of each chapter in your journal before solving exercises.
- Solve all practice problems on separate paper/journal (never squeezed into the margins of the book).
- No exercises available? Formulate 5 to 10 deep questions, write full answers, and seek validation from a teacher or mentor.
- Mistakes indicate diagnostic gaps: re-read the weak section and refine your summary before advancing.

### 2. Comparison: Passive Traditional Study vs. Active Systematic Method

| Passive Traditional Study (Low Retention) | Active Systematic Protocol (High Retention) |
| --- | --- |
| Passively watching instructors read lecture slides.<br>Skipping the index and introduction to jump "straight in".<br>Single superficial read while highlighting full paragraphs.<br>No structured summaries or research on unclear terms.<br>Re-reading entire textbooks in panic before exams. | Autonomous, structured deep work with authoritative texts.<br>Mapping index structure and checking prerequisites upfront.<br>Layered 3-pass reading (scan, flow, analytical).<br>Dedicated journal for definitions and researched concepts.<br>Streamlined pre-exam review using only summaries and problem sets. |

# Index

0. [Installing Oracle JDK 21](00-installing-java/unit-00.md)
1. [A Tour of the Java Language](01-java-source-and-main/unit-01.md)
2. [Values and Primitive Types](02-values-and-primitive-types/unit-02.md)
3. [Strings, Text Blocks, and Wrappers](03-strings-text-blocks-and-wrappers/unit-03.md)
4. [Operators, Casting, and Promotion](04-operators-casting-and-promotion/unit-04.md)
5. [Decisions and Switch Expressions](05-decisions-and-switch-expressions/unit-05.md)
6. [Loops, Labels, and Assertions](06-loops-labels-and-assertions/unit-06.md)
7. [Scope and `var`](07-scope-and-var/unit-07.md)
8. [Methods and Parameter Passing](08-methods-and-parameter-passing/unit-08.md)
9. [Static Members and Initialization](09-static-members-and-initialization/unit-09.md)
10. [Classes and Constructors](10-classes-and-constructors/unit-10.md)
11. [Access Control and Encapsulation](11-access-control-and-encapsulation/unit-11.md)
12. [Inheritance and Polymorphism](12-inheritance-and-polymorphism/unit-12.md)
13. [Abstract Classes and Interfaces](13-abstract-classes-and-interfaces/unit-13.md)
14. [Casting and `instanceof`](14-casting-and-instanceof/unit-14.md)
15. [Records, Sealed Types, and Patterns](15-records-sealed-and-patterns/unit-15.md)
16. [Exception Basics](16-exception-basics/unit-16.md)
17. [Try-With-Resources](17-try-with-resources/unit-17.md)
18. [Arrays](18-arrays/unit-18.md)
19. [Lists and ArrayList](19-lists-and-arraylist/unit-19.md)
20. [Collections Overview](20-collections-overview/unit-20.md)
21. [Sets, Queues, and Ordering](21-sets-queues-and-ordering/unit-21.md)
22. [Maps and Generics](22-maps-and-generics/unit-22.md)
23. [Lambdas and Functional Interfaces](23-functional-interfaces-and-lambdas/unit-23.md)
24. [Method References](24-method-references/unit-24.md)
25. [Stream Pipelines](25-stream-pipelines/unit-25.md)
26. [Collectors and Optional](26-collectors-and-optional/unit-26.md)
27. [Dates, Times, Instants, and Zones](27-date-time/unit-27.md)
28. [Formatting, Locales, and Resource Bundles](28-formatting-locales-and-resources/unit-28.md)
29. [Paths, Files, Attributes, and Traversal](29-paths-and-files/unit-29.md)
30. [Byte and Character I/O](30-byte-and-character-io/unit-30.md)
31. [Object Serialization](31-serialization/unit-31.md)
32. [Modules and Packages](32-modules-and-packages/unit-32.md)
33. [Executors and Synchronization](33-executors-and-synchronization/unit-33.md)
34. [Threads and Virtual Threads](34-threads-and-virtual-threads/unit-34.md)
35. [Math, StringBuilder, and Expression Precedence](35-math-stringbuilder-and-precedence/unit-35.md)
36. [Object Lifecycle, Nested Types, Enums, and Object Contracts](36-object-lifecycle-nested-types-and-enums/unit-36.md)
37. [Deques and Wildcard Generics](37-deques-and-wildcard-generics/unit-37.md)
38. [Advanced Streams and Parallel Processing](38-advanced-streams-and-parallel-processing/unit-38.md)
39. [Annotations and Java Logging](39-annotations-and-logging/unit-39.md)
40. [JPMS Services and Runtime Reflection](40-jpms-services-and-reflection/unit-40.md)
41. [JARs, Dependency Analysis, and Runtime Images](41-jars-and-runtime-images/unit-41.md)
42. [Java SE 21 Professional Exam Simulation](42-exam-conventions-and-objective-drills/unit-42.md)
43. [Ecommerce](43-jdbc-and-transactions/unit-43.md)

## 1Z0-830 Exam Objective Coverage

| Official Objective | Unit |
| --- | --- |
| Primitives, literals, wrappers, conversions, casting | [02](02-values-and-primitive-types/unit-02.md), [03](03-strings-text-blocks-and-wrappers/unit-03.md), [04](04-operators-casting-and-promotion/unit-04.md), [35](35-math-stringbuilder-and-precedence/unit-35.md) |
| Arithmetic, bitwise, shift, ternary and Boolean expressions; precedence; Math API | [04](04-operators-casting-and-promotion/unit-04.md), [35](35-math-stringbuilder-and-precedence/unit-35.md) |
| String queries/transforms, StringBuilder mutation/capacity, text blocks | [03](03-strings-text-blocks-and-wrappers/unit-03.md), [35](35-math-stringbuilder-and-precedence/unit-35.md) |
| Date, time, duration, period, instant, zones, DST | [27](27-date-time/unit-27.md) |
| if/else, switch statements and expressions | [05](05-decisions-and-switch-expressions/unit-05.md) |
| Loops, break, continue, labels | [06](06-loops-labels-and-assertions/unit-06.md) |
| Object creation, references, reassignment, reachability, GC | [10](10-classes-and-constructors/unit-10.md), [36](36-object-lifecycle-nested-types-and-enums/unit-36.md) |
| Nested class objects | [36](36-object-lifecycle-nested-types-and-enums/unit-36.md) |
| Classes, records, fields, methods, constructors, initializers | [09](09-static-members-and-initialization/unit-09.md), [10](10-classes-and-constructors/unit-10.md), [15](15-records-sealed-and-patterns/unit-15.md) |
| Overloading and varargs | [08](08-methods-and-parameter-passing/unit-08.md), [37](37-deques-and-wildcard-generics/unit-37.md) |
| Scope, encapsulation, immutable objects, var | [07](07-scope-and-var/unit-07.md), [10](10-classes-and-constructors/unit-10.md), [11](11-access-control-and-encapsulation/unit-11.md) |
| Inheritance, abstract/sealed types, records, polymorphism | [12](12-inheritance-and-polymorphism/unit-12.md), [13](13-abstract-classes-and-interfaces/unit-13.md), [14](14-casting-and-instanceof/unit-14.md), [15](15-records-sealed-and-patterns/unit-15.md) |
| Object/reference types, casts, instanceof, guarded/nested patterns and null cases | [12](12-inheritance-and-polymorphism/unit-12.md), [14](14-casting-and-instanceof/unit-14.md), [15](15-records-sealed-and-patterns/unit-15.md) |
| Object method overrides and contracts | [36](36-object-lifecycle-nested-types-and-enums/unit-36.md) |
| Interfaces, functional interfaces, private/static/default methods | [13](13-abstract-classes-and-interfaces/unit-13.md), [23](23-functional-interfaces-and-lambdas/unit-23.md) |
| Enums with fields, methods, constructors | [36](36-object-lifecycle-nested-types-and-enums/unit-36.md) |
| try/catch/finally, multi-catch, custom exceptions | [16](16-exception-basics/unit-16.md) |
| Try-with-resources, reverse closure and suppressed exceptions | [17](17-try-with-resources/unit-17.md) |
| Arrays algorithms; List, Set, Map, Queue, Deque and sequenced operations | [18](18-arrays/unit-18.md), [19](19-lists-and-arraylist/unit-19.md), [20](20-collections-overview/unit-20.md), [21](21-sets-queues-and-ordering/unit-21.md), [22](22-maps-and-generics/unit-22.md), [37](37-deques-and-wildcard-generics/unit-37.md) |
| Natural ordering, comparator composition and null ordering | [20](20-collections-overview/unit-20.md), [21](21-sets-queues-and-ordering/unit-21.md) |
| Generics and wildcards | [22](22-maps-and-generics/unit-22.md), [37](37-deques-and-wildcard-generics/unit-37.md) |
| Lambdas, Bi/operator/primitive functional interfaces and method references | [23](23-functional-interfaces-and-lambdas/unit-23.md), [24](24-method-references/unit-24.md) |
| Object and primitive streams; create/filter/map/sort/process | [25](25-stream-pipelines/unit-25.md), [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Stream generation, prefix operations, concatenation, flattening and reduction | [25](25-stream-pipelines/unit-25.md), [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Primitive optionals, statistics and Spliterator behavior | [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Grouping, partitioning, downstream/nested collectors and toMap collisions | [26](26-collectors-and-optional/unit-26.md), [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Sequential and parallel streams | [34](34-threads-and-virtual-threads/unit-34.md), [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Modules, exports/opens, dependencies, reflection | [32](32-modules-and-packages/unit-32.md), [40](40-jpms-services-and-reflection/unit-40.md) |
| JPMS services, providers and consumers | [40](40-jpms-services-and-reflection/unit-40.md) |
| Modular/non-modular JARs, automatic/unnamed modules | [40](40-jpms-services-and-reflection/unit-40.md), [41](41-jars-and-runtime-images/unit-41.md) |
| Runtime images and migration tooling | [41](41-jars-and-runtime-images/unit-41.md) |
| Platform and virtual threads, Runnable and Callable | [33](33-executors-and-synchronization/unit-33.md), [34](34-threads-and-virtual-threads/unit-34.md) |
| Executors, scheduling, Future timeout/cancellation and coordination APIs | [33](33-executors-and-synchronization/unit-33.md), [34](34-threads-and-virtual-threads/unit-34.md) |
| Thread safety, locks, interruption, atomics and concurrent collections | [33](33-executors-and-synchronization/unit-33.md), [34](34-threads-and-virtual-threads/unit-34.md) |
| Concurrent collection processing and parallel streams | [34](34-threads-and-virtual-threads/unit-34.md), [38](38-advanced-streams-and-parallel-processing/unit-38.md) |
| Console, Scanner, byte/character bridges and writer behavior | [30](30-byte-and-character-io/unit-30.md) |
| Serialization graphs, transient/static state, compatibility and failures | [31](31-serialization/unit-31.md) |
| Path construction, options, stream/visitor traversal, CRUD and attributes | [29](29-paths-and-files/unit-29.md) |
| Locales and resource bundles | [28](28-formatting-locales-and-resources/unit-28.md) |
| Messages, dates, times, numbers, currency, percentages | [27](27-date-time/unit-27.md), [28](28-formatting-locales-and-resources/unit-28.md) |
| Java Logging API | [39](39-annotations-and-logging/unit-39.md) |
| Override, FunctionalInterface, Deprecated, SuppressWarnings, SafeVarargs | [23](23-functional-interfaces-and-lambdas/unit-23.md), [37](37-deques-and-wildcard-generics/unit-37.md), [39](39-annotations-and-logging/unit-39.md) |
| Official code-fragment assumptions | [42](42-exam-conventions-and-objective-drills/unit-42.md) |

# Checking the Course

One command checks that the course does what its lessons say. It needs only a JDK, 21 or later, and works the same on Linux, macOS and Windows. From the repository root:

```sh
java Verify.java
```

It runs the documented commands of every unit, compares what each program prints with the output its lesson promises, and follows every link between the lessons. Whatever it cannot check yet is listed as not checked. To check some units only, name them: `java Verify.java 02 18`.

# Licence

The source code is licensed under the Apache License 2.0: see [LICENSE](LICENSE). The lessons and every other text are licensed under Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International: see [LICENSE-docs.md](LICENSE-docs.md). Software redistributed with the course keeps its own licence: see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

# Disclaimer

This is an independent study course. It is not affiliated with, sponsored by or endorsed by Oracle. Oracle and Java are registered trademarks of Oracle and/or its affiliates. Every question in this course is original practice material written for it; none is a real exam question.
