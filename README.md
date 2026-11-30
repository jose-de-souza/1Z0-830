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
- **Quizzes** make you retrieve and apply what you learned instead of mistaking recognition for mastery. Every teaching unit ends with ten exam-level questions; every option is explained, and the code of each question is a file you can run.
- **Worked traces** follow one longer example step by step, so that you learn to diagnose compiler messages, unexpected output, and exceptions systematically.
- **Coding challenges and practice labs** require you to change or extend the programs independently. This is where borrowed understanding becomes your own skill.
- **Independent run instructions** show the exact terminal commands needed to compile, execute, test, and inspect each unit without an IDE hiding the process.
- **Diagrams and worked examples** make object relationships, module boundaries, stream pipelines, concurrency, persistence, and application architecture easier to see and trace.
- **Objective coverage** maps the official `1Z0-830` topics to the units that teach them, giving you a precise revision route.

And then there are the mock exams. [Unit 42](42-exam-simulation/unit-42.md) has three of them, each with 50 questions for 120 minutes, built to one blueprint, with the rules for sitting them and a page of answers that explains every option. Every key is run by the verifier. Sit each one in a single uninterrupted session, and afterwards read the explanations of the questions you missed and of those you only guessed.

## The Ecommerce Journey

Throughout the course, Ecommerce-flavored examples give isolated Java features a recognizable business context. Concepts that begin as values, classes, collections, exceptions, streams, modules, concurrency, annotations, and persistence decisions eventually meet in [Unit 43](43-ecommerce/unit-43.md).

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

# Course Map

The course has 44 units in eleven parts. Study them in order: no unit uses a language feature before the unit that teaches it, and every unit names its prerequisites at the top. The hours are the study times stated in the units: reading with the examples open, the quiz, and the practice lab.

| Part | Units | Hours |
| --- | --- | --- |
| [Part 1: Getting Started](#part-1-getting-started) | 00 to 01 | 5 |
| [Part 2: Values and Control Flow](#part-2-values-and-control-flow) | 02 to 08 | 26 |
| [Part 3: Classes and Objects](#part-3-classes-and-objects) | 09 to 17 | 40 |
| [Part 4: Exceptions](#part-4-exceptions) | 18 to 19 | 7.5 |
| [Part 5: Collections and Generics](#part-5-collections-and-generics) | 20 to 25 | 27.5 |
| [Part 6: Lambdas and Streams](#part-6-lambdas-and-streams) | 26 to 30 | 23 |
| [Part 7: Dates, Localization and I/O](#part-7-dates-localization-and-io) | 31 to 35 | 22 |
| [Part 8: Concurrency](#part-8-concurrency) | 36 to 37 | 10.5 |
| [Part 9: Modules, Packaging, Annotations and Logging](#part-9-modules-packaging-annotations-and-logging) | 38 to 41 | 20 |
| [Part 10: The Mock Exams](#part-10-the-mock-exams) | 42 | 14 |
| [Part 11: After the Exam](#part-11-after-the-exam) | 43 and the web primer | 22 |
| Whole course | 00 to 43 | 217.5 |

Parts 1 to 10 are the exam track, about 195 hours. At ten hours a week that is five months. Part 11 is not asked in the exam; it is what the exam knowledge is for.

## Part 1: Getting Started

A working JDK, the three ways this course runs a program, and a first walk through the language.

| Unit | Title | Hours |
| --- | --- | --- |
| 00 | [Installing Java and Running a Program](00-installing-java/unit-00.md) | 2 |
| 01 | [A Tour of the Java Language](01-a-tour-of-the-java-language/unit-01.md) | 3 |

## Part 2: Values and Control Flow

Types, literals, text, operators, decisions, loops and scope: the rules hidden inside every short exam snippet.

| Unit | Title | Hours |
| --- | --- | --- |
| 02 | [Values and Primitive Types](02-values-and-primitive-types/unit-02.md) | 3 |
| 03 | [Strings, Text Blocks, and Wrappers](03-strings-text-blocks-and-wrappers/unit-03.md) | 4 |
| 04 | [Operators, Casting, and Promotion](04-operators-casting-and-promotion/unit-04.md) | 4 |
| 05 | [Math, StringBuilder, and Expression Precedence](05-math-stringbuilder-and-precedence/unit-05.md) | 4 |
| 06 | [Decisions and Switch Expressions](06-decisions-and-switch-expressions/unit-06.md) | 4 |
| 07 | [Loops, Labels, and Assertions](07-loops-labels-and-assertions/unit-07.md) | 4 |
| 08 | [Scope and `var`](08-scope-and-var/unit-08.md) | 3 |

## Part 3: Classes and Objects

Methods, initialization order, encapsulation, inheritance, interfaces, nested types, enums, records, sealed types and patterns. The largest exam objective.

| Unit | Title | Hours |
| --- | --- | --- |
| 09 | [Methods and Parameter Passing](09-methods-and-parameter-passing/unit-09.md) | 4 |
| 10 | [Static Members and Initialization](10-static-members-and-initialization/unit-10.md) | 4 |
| 11 | [Classes and Constructors](11-classes-and-constructors/unit-11.md) | 4 |
| 12 | [Access Control and Encapsulation](12-access-control-and-encapsulation/unit-12.md) | 4 |
| 13 | [Inheritance and Polymorphism](13-inheritance-and-polymorphism/unit-13.md) | 5 |
| 14 | [Abstract Classes and Interfaces](14-abstract-classes-and-interfaces/unit-14.md) | 5 |
| 15 | [Object Lifecycle, Nested Types, Enums, and Object Contracts](15-object-lifecycle-nested-types-and-enums/unit-15.md) | 6 |
| 16 | [Casting and `instanceof`](16-casting-and-instanceof/unit-16.md) | 3 |
| 17 | [Records, Sealed Types, and Patterns](17-records-sealed-and-patterns/unit-17.md) | 5 |

## Part 4: Exceptions

What is thrown, what must be caught or declared, and what is closed in which order.

| Unit | Title | Hours |
| --- | --- | --- |
| 18 | [Exception Basics](18-exception-basics/unit-18.md) | 4 |
| 19 | [Try-With-Resources](19-try-with-resources/unit-19.md) | 3.5 |

## Part 5: Collections and Generics

Arrays, lists, sets, queues, maps and deques, their ordering, and the generic types that hold them together.

| Unit | Title | Hours |
| --- | --- | --- |
| 20 | [Arrays](20-arrays/unit-20.md) | 4 |
| 21 | [Lists and ArrayList](21-lists-and-arraylist/unit-21.md) | 4.5 |
| 22 | [Collections Overview](22-collections-overview/unit-22.md) | 4 |
| 23 | [Sets, Queues, and Ordering](23-sets-queues-and-ordering/unit-23.md) | 5 |
| 24 | [Maps and Generics](24-maps-and-generics/unit-24.md) | 5 |
| 25 | [Deques and Wildcard Generics](25-deques-and-wildcard-generics/unit-25.md) | 5 |

## Part 6: Lambdas and Streams

Functional interfaces, method references, pipelines, collectors, `Optional` and parallel streams.

| Unit | Title | Hours |
| --- | --- | --- |
| 26 | [Lambdas and Functional Interfaces](26-functional-interfaces-and-lambdas/unit-26.md) | 4.5 |
| 27 | [Method References](27-method-references/unit-27.md) | 3.5 |
| 28 | [Stream Pipelines](28-stream-pipelines/unit-28.md) | 5 |
| 29 | [Collectors and Optional](29-collectors-and-optional/unit-29.md) | 5 |
| 30 | [Advanced Streams and Parallel Processing](30-advanced-streams-and-parallel-processing/unit-30.md) | 5 |

## Part 7: Dates, Localization and I/O

The date and time API, formatting for a locale, files and paths, byte and character streams, serialization.

| Unit | Title | Hours |
| --- | --- | --- |
| 31 | [Dates, Times, Instants, and Zones](31-date-time/unit-31.md) | 4.5 |
| 32 | [Formatting, Locales, and Resource Bundles](32-formatting-locales-and-resources/unit-32.md) | 4.5 |
| 33 | [Paths, Files, Attributes, and Traversal](33-paths-and-files/unit-33.md) | 4.5 |
| 34 | [Byte and Character I/O](34-byte-and-character-io/unit-34.md) | 4.5 |
| 35 | [Object Serialization](35-serialization/unit-35.md) | 4 |

## Part 8: Concurrency

Platform and virtual threads, executors, locks, atomics and concurrent collections.

| Unit | Title | Hours |
| --- | --- | --- |
| 36 | [Threads and Virtual Threads](36-threads-and-virtual-threads/unit-36.md) | 4.5 |
| 37 | [Executors and Synchronization](37-executors-and-synchronization/unit-37.md) | 6 |

## Part 9: Modules, Packaging, Annotations and Logging

Modules and services, JAR files and runtime images, reflection, annotations and the logging API.

| Unit | Title | Hours |
| --- | --- | --- |
| 38 | [Modules and Packages](38-modules-and-packages/unit-38.md) | 5 |
| 39 | [JPMS Services and Runtime Reflection](39-jpms-services-and-reflection/unit-39.md) | 5 |
| 40 | [JARs, Dependency Analysis, and Runtime Images](40-jars-and-runtime-images/unit-40.md) | 5 |
| 41 | [Annotations and Java Logging](41-annotations-and-logging/unit-41.md) | 5 |

## Part 10: The Mock Exams

[Unit 42](42-exam-simulation/unit-42.md) teaches nothing new. It has three mock exams of 50 questions for 120 minutes each, built to one blueprint, the rules for sitting them, and a page of answers that explains every option. Plan 2 hours for each exam in one sitting and 2 to 3 hours to review it.

## Part 11: After the Exam

A certificate gets you the interview; the work itself is a web application on a database. [Unit 43](43-ecommerce/unit-43.md) is that work in small, and none of it is asked in the exam:

- **JDBC and transactions** (2 hours): connections, bound values, result sets, commit and rollback, with nothing but the JDK and the H2 driver.
- **The Ecommerce application** (5 hours of reading, 5 hours for two labs): catalog, customers, checkout, sales and orders, with tests that prove a declined payment changes no table.
- **Two small frameworks from source**: [`springboot-mini`](43-ecommerce/src/springboot-mini) (container, injection, transactional proxy, routes) and [`jpa-mini`](43-ecommerce/src/jpa-mini) (entities, repositories, lazy loading). The unit shows each next to the real Spring Boot and Jakarta Persistence code, so that the annotations you will meet at work are no longer magic.
- **The [web primer](43-ecommerce/web-primer.md)** (8 hours): HTML, CSS and JavaScript for a Java developer, read with the browser's developer tools open. It does not make you a front-end developer. It makes you the one who can add a button, from the form to the database, when the task lands on your desk.

# 1Z0-830 Exam Objective Coverage

Oracle groups the exam topics into ten objectives. This table shows the units that name each objective in their header, and how many of the 50 questions of each mock exam belong to it. Oracle does not publish how many questions an objective gets; the numbers follow the size of each objective in its list. [Unit 41](41-annotations-and-logging/unit-41.md) teaches annotations and the logging API, which the topic list expects besides the ten objectives.

| Objective | Units | Questions in each mock exam |
| --- | --- | --- |
| Handling Date, Time, Text, Numeric and Boolean Values | [02](02-values-and-primitive-types/unit-02.md), [03](03-strings-text-blocks-and-wrappers/unit-03.md), [04](04-operators-casting-and-promotion/unit-04.md), [05](05-math-stringbuilder-and-precedence/unit-05.md), [31](31-date-time/unit-31.md) | 6 |
| Controlling Program Flow | [06](06-decisions-and-switch-expressions/unit-06.md), [07](07-loops-labels-and-assertions/unit-07.md) | 4 |
| Using Object-Oriented Concepts in Java | [08](08-scope-and-var/unit-08.md), [09](09-methods-and-parameter-passing/unit-09.md), [10](10-static-members-and-initialization/unit-10.md), [11](11-classes-and-constructors/unit-11.md), [12](12-access-control-and-encapsulation/unit-12.md), [13](13-inheritance-and-polymorphism/unit-13.md), [14](14-abstract-classes-and-interfaces/unit-14.md), [15](15-object-lifecycle-nested-types-and-enums/unit-15.md), [16](16-casting-and-instanceof/unit-16.md), [17](17-records-sealed-and-patterns/unit-17.md) | 11 |
| Handling Exceptions | [18](18-exception-basics/unit-18.md), [19](19-try-with-resources/unit-19.md) | 4 |
| Working with Arrays and Collections | [20](20-arrays/unit-20.md), [21](21-lists-and-arraylist/unit-21.md), [22](22-collections-overview/unit-22.md), [23](23-sets-queues-and-ordering/unit-23.md), [24](24-maps-and-generics/unit-24.md), [25](25-deques-and-wildcard-generics/unit-25.md) | 5 |
| Working with Streams and Lambda Expressions | [26](26-functional-interfaces-and-lambdas/unit-26.md), [27](27-method-references/unit-27.md), [28](28-stream-pipelines/unit-28.md), [29](29-collectors-and-optional/unit-29.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) | 7 |
| Packaging and Deploying Java Code | [00](00-installing-java/unit-00.md), [38](38-modules-and-packages/unit-38.md), [39](39-jpms-services-and-reflection/unit-39.md), [40](40-jars-and-runtime-images/unit-40.md) | 4 |
| Managing Concurrent Code Execution | [36](36-threads-and-virtual-threads/unit-36.md), [37](37-executors-and-synchronization/unit-37.md) | 4 |
| Using Java I/O API | [33](33-paths-and-files/unit-33.md), [34](34-byte-and-character-io/unit-34.md), [35](35-serialization/unit-35.md) | 3 |
| Implementing Localization | [32](32-formatting-locales-and-resources/unit-32.md) | 2 |

The objective wording is the one of Oracle's topic list when the course was written. Before you book, compare it with the [exam page](https://mylearn.oracle.com/ou/exam/java-se-21-developer-professional-1z0-830/105037/139080/220555).

## Topic by Topic

For revision: every topic of the list, and where it is taught.

| Topic | Units |
| --- | --- |
| Primitives, literals, wrappers, conversions, casting | [02](02-values-and-primitive-types/unit-02.md), [03](03-strings-text-blocks-and-wrappers/unit-03.md), [04](04-operators-casting-and-promotion/unit-04.md), [05](05-math-stringbuilder-and-precedence/unit-05.md) |
| Arithmetic, bitwise, shift, ternary and Boolean expressions; precedence; Math API | [04](04-operators-casting-and-promotion/unit-04.md), [05](05-math-stringbuilder-and-precedence/unit-05.md) |
| String queries/transforms, StringBuilder mutation/capacity, text blocks | [03](03-strings-text-blocks-and-wrappers/unit-03.md), [05](05-math-stringbuilder-and-precedence/unit-05.md) |
| Date, time, duration, period, instant, zones, DST | [31](31-date-time/unit-31.md) |
| if/else, switch statements and expressions | [06](06-decisions-and-switch-expressions/unit-06.md) |
| Loops, break, continue, labels | [07](07-loops-labels-and-assertions/unit-07.md) |
| Object creation, references, reassignment, reachability, GC | [11](11-classes-and-constructors/unit-11.md), [15](15-object-lifecycle-nested-types-and-enums/unit-15.md) |
| Nested class objects | [15](15-object-lifecycle-nested-types-and-enums/unit-15.md) |
| Classes, records, fields, methods, constructors, initializers | [10](10-static-members-and-initialization/unit-10.md), [11](11-classes-and-constructors/unit-11.md), [17](17-records-sealed-and-patterns/unit-17.md) |
| Overloading and varargs | [09](09-methods-and-parameter-passing/unit-09.md), [25](25-deques-and-wildcard-generics/unit-25.md) |
| Scope, encapsulation, immutable objects, var | [08](08-scope-and-var/unit-08.md), [11](11-classes-and-constructors/unit-11.md), [12](12-access-control-and-encapsulation/unit-12.md) |
| Inheritance, abstract/sealed types, records, polymorphism | [13](13-inheritance-and-polymorphism/unit-13.md), [14](14-abstract-classes-and-interfaces/unit-14.md), [16](16-casting-and-instanceof/unit-16.md), [17](17-records-sealed-and-patterns/unit-17.md) |
| Object/reference types, casts, instanceof, guarded/nested patterns and null cases | [13](13-inheritance-and-polymorphism/unit-13.md), [16](16-casting-and-instanceof/unit-16.md), [17](17-records-sealed-and-patterns/unit-17.md) |
| Object method overrides and contracts | [15](15-object-lifecycle-nested-types-and-enums/unit-15.md) |
| Interfaces, functional interfaces, private/static/default methods | [14](14-abstract-classes-and-interfaces/unit-14.md), [26](26-functional-interfaces-and-lambdas/unit-26.md) |
| Enums with fields, methods, constructors | [15](15-object-lifecycle-nested-types-and-enums/unit-15.md) |
| try/catch/finally, multi-catch, custom exceptions | [18](18-exception-basics/unit-18.md) |
| Try-with-resources, reverse closure and suppressed exceptions | [19](19-try-with-resources/unit-19.md) |
| Arrays algorithms; List, Set, Map, Queue, Deque and sequenced operations | [20](20-arrays/unit-20.md), [21](21-lists-and-arraylist/unit-21.md), [22](22-collections-overview/unit-22.md), [23](23-sets-queues-and-ordering/unit-23.md), [24](24-maps-and-generics/unit-24.md), [25](25-deques-and-wildcard-generics/unit-25.md) |
| Natural ordering, comparator composition and null ordering | [22](22-collections-overview/unit-22.md), [23](23-sets-queues-and-ordering/unit-23.md) |
| Generics and wildcards | [24](24-maps-and-generics/unit-24.md), [25](25-deques-and-wildcard-generics/unit-25.md) |
| Lambdas, Bi/operator/primitive functional interfaces and method references | [26](26-functional-interfaces-and-lambdas/unit-26.md), [27](27-method-references/unit-27.md) |
| Object and primitive streams; create/filter/map/sort/process | [28](28-stream-pipelines/unit-28.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Stream generation, prefix operations, concatenation, flattening and reduction | [28](28-stream-pipelines/unit-28.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Primitive optionals, statistics and Spliterator behavior | [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Grouping, partitioning, downstream/nested collectors and toMap collisions | [29](29-collectors-and-optional/unit-29.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Sequential and parallel streams | [36](36-threads-and-virtual-threads/unit-36.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Modules, exports/opens, dependencies, reflection | [38](38-modules-and-packages/unit-38.md), [39](39-jpms-services-and-reflection/unit-39.md) |
| JPMS services, providers and consumers | [39](39-jpms-services-and-reflection/unit-39.md) |
| Modular/non-modular JARs, automatic/unnamed modules | [39](39-jpms-services-and-reflection/unit-39.md), [40](40-jars-and-runtime-images/unit-40.md) |
| Runtime images and migration tooling | [40](40-jars-and-runtime-images/unit-40.md) |
| Platform and virtual threads, Runnable and Callable | [37](37-executors-and-synchronization/unit-37.md), [36](36-threads-and-virtual-threads/unit-36.md) |
| Executors, scheduling, Future timeout/cancellation and coordination APIs | [37](37-executors-and-synchronization/unit-37.md), [36](36-threads-and-virtual-threads/unit-36.md) |
| Thread safety, locks, interruption, atomics and concurrent collections | [37](37-executors-and-synchronization/unit-37.md), [36](36-threads-and-virtual-threads/unit-36.md) |
| Concurrent collection processing and parallel streams | [36](36-threads-and-virtual-threads/unit-36.md), [30](30-advanced-streams-and-parallel-processing/unit-30.md) |
| Console, Scanner, byte/character bridges and writer behavior | [34](34-byte-and-character-io/unit-34.md) |
| Serialization graphs, transient/static state, compatibility and failures | [35](35-serialization/unit-35.md) |
| Path construction, options, stream/visitor traversal, CRUD and attributes | [33](33-paths-and-files/unit-33.md) |
| Locales and resource bundles | [32](32-formatting-locales-and-resources/unit-32.md) |
| Messages, dates, times, numbers, currency, percentages | [31](31-date-time/unit-31.md), [32](32-formatting-locales-and-resources/unit-32.md) |
| Java Logging API | [41](41-annotations-and-logging/unit-41.md) |
| Override, FunctionalInterface, Deprecated, SuppressWarnings, SafeVarargs | [26](26-functional-interfaces-and-lambdas/unit-26.md), [25](25-deques-and-wildcard-generics/unit-25.md), [41](41-annotations-and-logging/unit-41.md) |
| Official code-fragment assumptions | [42](42-exam-simulation/unit-42.md) |

# Checking the Course

One command checks that the course does what its lessons say. It needs only a JDK, 21 or later, and works the same on Linux, macOS and Windows. From the repository root:

```sh
java Verify.java
```

It runs the documented commands of every unit, compares what each program prints with the output its lesson promises, confirms that lines quoted from a file stand in that file, and follows every link between the lessons. Whatever it cannot check yet is listed as not checked. To check some units only, name them: `java Verify.java 02 18`.

# Licence

The source code is licensed under the Apache License 2.0: see [LICENSE](LICENSE). The lessons and every other text are licensed under Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International: see [LICENSE-docs.md](LICENSE-docs.md). Software redistributed with the course keeps its own licence: see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

# Disclaimer

This is an independent study course. It is not affiliated with, sponsored by or endorsed by Oracle. Oracle and Java are registered trademarks of Oracle and/or its affiliates. Every question in this course is original practice material written for it; none is a real exam question.

# Units That Moved

The units were reordered once so that nothing is used before it is taught. If you kept a link or a bookmark, this is where each unit went.

| Was | Now |
| --- | --- |
| `01-java-source-and-main` | `01-a-tour-of-the-java-language` |
| `05-decisions-and-switch-expressions` | `06-decisions-and-switch-expressions` |
| `06-loops-labels-and-assertions` | `07-loops-labels-and-assertions` |
| `07-scope-and-var` | `08-scope-and-var` |
| `08-methods-and-parameter-passing` | `09-methods-and-parameter-passing` |
| `09-static-members-and-initialization` | `10-static-members-and-initialization` |
| `10-classes-and-constructors` | `11-classes-and-constructors` |
| `11-access-control-and-encapsulation` | `12-access-control-and-encapsulation` |
| `12-inheritance-and-polymorphism` | `13-inheritance-and-polymorphism` |
| `13-abstract-classes-and-interfaces` | `14-abstract-classes-and-interfaces` |
| `14-casting-and-instanceof` | `16-casting-and-instanceof` |
| `15-records-sealed-and-patterns` | `17-records-sealed-and-patterns` |
| `16-exception-basics` | `18-exception-basics` |
| `17-try-with-resources` | `19-try-with-resources` |
| `18-arrays` | `20-arrays` |
| `19-lists-and-arraylist` | `21-lists-and-arraylist` |
| `20-collections-overview` | `22-collections-overview` |
| `21-sets-queues-and-ordering` | `23-sets-queues-and-ordering` |
| `22-maps-and-generics` | `24-maps-and-generics` |
| `23-functional-interfaces-and-lambdas` | `26-functional-interfaces-and-lambdas` |
| `24-method-references` | `27-method-references` |
| `25-stream-pipelines` | `28-stream-pipelines` |
| `26-collectors-and-optional` | `29-collectors-and-optional` |
| `27-date-time` | `31-date-time` |
| `28-formatting-locales-and-resources` | `32-formatting-locales-and-resources` |
| `29-paths-and-files` | `33-paths-and-files` |
| `30-byte-and-character-io` | `34-byte-and-character-io` |
| `31-serialization` | `35-serialization` |
| `32-modules-and-packages` | `38-modules-and-packages` |
| `33-executors-and-synchronization` | `37-executors-and-synchronization` |
| `34-threads-and-virtual-threads` | `36-threads-and-virtual-threads` |
| `35-math-stringbuilder-and-precedence` | `05-math-stringbuilder-and-precedence` |
| `36-object-lifecycle-nested-types-and-enums` | `15-object-lifecycle-nested-types-and-enums` |
| `37-deques-and-wildcard-generics` | `25-deques-and-wildcard-generics` |
| `38-advanced-streams-and-parallel-processing` | `30-advanced-streams-and-parallel-processing` |
| `39-annotations-and-logging` | `41-annotations-and-logging` |
| `40-jpms-services-and-reflection` | `39-jpms-services-and-reflection` |
| `41-jars-and-runtime-images` | `40-jars-and-runtime-images` |
| `42-exam-conventions-and-objective-drills` | `42-exam-simulation` |
| `43-jdbc-and-transactions` | `43-ecommerce` |
| `mock-exam-ansers.md` | `mock-exam-answers.md` |
