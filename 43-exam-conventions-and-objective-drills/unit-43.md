# Reading Java Code Questions

## Goal

Apply Oracle's stated code-fragment assumptions consistently and diagnose mixed-objective Java 21 questions without inventing missing errors or overlooking supplied context.

## Run This Unit Independently

```sh
javac --release 21 ExamConventionsExample.java
java ExamConventionsExample
```

## Oracle Code-Fragment Assumptions

When an exam fragment omits package or import statements and the question does not ask about those omissions, assume the classes share a suitable package or required imports exist. When filenames or directories are omitted, assume classes are arranged in one file or separate files in one directory as needed for otherwise valid compilation.

Treat unintended visual line wrapping as display wrapping when a hard line break would alone create the error. A fragment can omit supporting declarations and environment; assume the necessary support exists when the question describes it. Take descriptive comments such as `// valid getters are here` at face value unless the question tests that code.

These assumptions do not excuse errors shown in the fragment. Type mismatches, illegal access, unreachable code, invalid module directives, and runtime failures still matter. Analyze only the code and assumptions supplied by the question; do not infer an unrelated omission.

## A Four-Pass Method

**Pass 1: compilation context.** Apply the stated assumptions, identify source level, packages/modules when relevant, declarations, scope, accessibility, and checked exceptions.

**Pass 2: types and overloads.** Write compile-time types beside expressions. Resolve promotion, boxing, generics, overloads, target typing, casts, and pattern-variable scope before considering runtime values.

**Pass 3: execution flow and state.** Trace initialization, branches, loops, exceptions, resource closing, stream consumption, thread coordination, and transactions in order. Record mutations and aliases explicitly.

**Pass 4: API contracts.** Apply the exact contracts for collections, streams, date-time, I/O, localization, concurrency, modules, and other tested APIs. Only then select all answers required by the stem.

## Practice Method

Use these four steps for each question:

1. **Teach back:** state the rule and its boundary without code.
2. **Predict:** determine compilation, output, exception, or state before running.
3. **Modify:** make one requested behavior observable while preserving other behavior.
4. **Diagnose:** read the first diagnostic or failure, classify its phase, and make the smallest justified repair.

Mixed questions should still have one trace. For the example, first resolve the sealed hierarchy and exhaustive pattern switch, then trace stream element transformation, then apply `partitioningBy`'s Boolean-key contract. Do not reason about all three simultaneously.

## Reading the Example

The compiler proves that the switch handles every permitted Result subtype. Each stream element becomes one String before the collector sees it. The partition predicate returns true only for error messages, so the map's true key contains the failure description.

## First Mental Model

An exam fragment is a controlled model with stated assumptions. Remove irrelevant uncertainty, then move from compilation to types, execution, and library contracts in a fixed order.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| code fragment | Source shown without all surrounding declarations or environment. |
| distractor | An option designed to be plausible but incorrect under the tested rules. |
| teach back | Explaining a rule and boundary from memory. |
| repair | The smallest change that corrects the identified defect. |

## Exam Traps

- Do not reject a fragment solely for omitted imports when Oracle says to assume them.
- Do not apply runtime dispatch before proving the code compiles.
- “Choose two” requires evaluating every option independently.
- A familiar API name is not a substitute for its exact contract.
- Running code after predicting is feedback; running first does not train exam reasoning.

## Quiz

1. A fragment omits imports and the question does not mention them. What should you assume?

   - [ ] A. Required imports exist.
   - [ ] B. The fragment always fails compilation.
   - [ ] C. Every type belongs to `java.lang`.
   - [ ] D. Imports are decided at runtime.

<details>
<summary>Show answer</summary>

A. Oracle explicitly removes omitted imports from consideration unless the question tests them.

</details>

<br>

2. Which reasoning order is most reliable for a mixed fragment?

   - [ ] A. Compilation, types, execution, API contracts
   - [ ] B. Output guess, imports, compilation, types
   - [ ] C. Runtime dispatch, then syntax
   - [ ] D. Read only the answer choices

<details>
<summary>Show answer</summary>

A. Later reasoning is meaningful only after earlier phases establish valid code and types.

</details>

<br>

3. A descriptive comment says valid accessors exist outside the fragment. What should you do?

   - [ ] A. Accept the described supporting code.
   - [ ] B. Invent invalid accessor bodies.
   - [ ] C. Reject the fragment for missing methods.
   - [ ] D. Assume reflection creates them.

<details>
<summary>Show answer</summary>

A. Descriptive comments are taken at face value under the official assumptions.

</details>

## Debugging

When two answers seem possible, write the exact rule supporting each and identify which assumption, compile-time type, execution step, or API contract distinguishes them. If no rule distinguishes them, identify the missing information and explain what would resolve the question.

## Practice Lab

For every official objective domain, create one teach-back card, one prediction fragment, one modification task, and one diagnosis task. Complete them under time limits, record confidence before checking, and revisit low-confidence rules through their owning units.

**Deliverable:** A domain-indexed repair notebook containing at least forty drills, predicted answers, observed results, and links to the teaching section that justifies each correction.