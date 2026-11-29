[Index](../README.md) | Previous: [41 Annotations and Java Logging](../41-annotations-and-logging/unit-41.md) | Next: [43 Ecommerce](../43-ecommerce/unit-43.md)

# Java SE 21 Professional Exam Simulation

| | |
| --- | --- |
| Exam objective | All of them. This unit teaches nothing new; it tests Units 02 to 41 under exam conditions. |
| Prerequisites | Every earlier unit, with its quiz done. |
| Study time | 2 hours for each mock exam in one sitting, and 2 to 3 hours to review it. |

## Goal

After this unit you know whether you are ready. You have sat full-length exams of 50 questions in 120 minutes, you know your score against the pass mark, and for every question you missed you know the rule behind it and the unit that teaches it.

The questions are original practice material. They are not copied from Oracle's exam and not reconstructed from it.

## The Real Exam

| | |
| --- | --- |
| Exam | Java SE 21 Developer Professional, `1Z0-830` |
| Questions | 50, multiple choice; some ask for two or three options |
| Time | 120 minutes |
| Pass mark | 68 percent, which is 34 questions |

These values are the ones published when this unit was written. Price, delivery and rules change; check them on Oracle's pages before you pay or book:

- [Java SE 21 Developer Professional, 1Z0-830](https://mylearn.oracle.com/ou/exam/java-se-21-developer-professional-1z0-830/105037/139080/220555)
- [Oracle Certification Program Guidelines](https://www.oracle.com/education/certification/guidelines/)
- [Oracle University Exam Preparation](https://www.oracle.com/education/certification/exam-prep/)

What to know about the day itself:

- The exam is bought as an exam attempt in an Oracle MyLearn account. The name of the account must be the name on the identity document you will show.
- An online exam is supervised through camera and microphone. You are alone in the room, the desk is empty, there is one screen, and you do not speak, read aloud or look away from the screen for long. Paper is not allowed; the exam software has a whiteboard.
- Check in early. A lost connection or a broken rule can end the attempt.
- Never use collections of "real exam questions". Oracle treats using or sharing exam content as misconduct, and can withdraw a certificate for it.

## Blueprint

Every mock exam of this unit is built to the same plan. The number of questions for each objective:

| Objective | Questions |
| --- | --- |
| Handling Date, Time, Text, Numeric and Boolean Values | 6 |
| Controlling Program Flow | 4 |
| Using Object-Oriented Concepts in Java | 11 |
| Handling Exceptions | 4 |
| Working with Arrays and Collections | 5 |
| Working with Streams and Lambda Expressions | 7 |
| Packaging and Deploying Java Code | 4 |
| Managing Concurrent Code Execution | 4 |
| Using Java I/O API | 3 |
| Implementing Localization | 2 |

Oracle publishes the objectives and not how many questions each gets. The numbers above follow the size of each objective in Oracle's list. The verifier of the course counts the questions of each exam against this table.

The rest of the plan:

- 37 questions have one right option, 10 say "Choose two" and 3 say "Choose three".
- Among the questions with one right option, each of the letters A to E is the right one seven or eight times. Guessing a favourite letter gains nothing.
- The questions come in mixed order, not objective by objective.
- Every question has five options, and every option is explained on the answers page.
- Every key is checked by a program. Each question has a file, such as `exam-1/Q07.java`, that states at its top what the compiler or the running program must do, and the verifier confirms it on every change of the course. A question about modules or JAR files has a folder with a `Case.txt` in place of the file.

## How to Sit a Mock Exam

Sit it once, in one piece, as the real one.

1. Set aside 135 minutes without interruption: 15 to get ready, 120 for the exam.
2. Put away the course, the JDK and the phone. Do not compile, do not search, do not ask anybody or anything.
3. Take a sheet of paper, write the numbers 1 to 50 on it, and note your letters there. (The real exam has no paper; this is for scoring.)
4. Start a timer at 120 minutes before you read the first question, and do not stop it.
5. For "Choose two" and "Choose three", note exactly that many letters.
6. When the timer ends, stop. Note which question you had reached and which ones you had only guessed.

The time allows 2 minutes and 24 seconds for a question. Check yourself against the clock:

| Time gone | You should have finished |
| --- | --- |
| 24 minutes | question 10 |
| 48 minutes | question 20 |
| 72 minutes | question 30 |
| 96 minutes | question 40 |
| 110 minutes | question 50; ten minutes are left for the marked ones |

A question that has taken four minutes gets your best guess and a mark, and you go on. One hard question must not cost you three easy ones. There is no penalty for a wrong answer: never leave a question empty.

## Exam Conventions

Oracle's questions show fragments. Unless a question is about exactly that point:

- imports that are not shown exist;
- file names and folders are as they must be;
- a declaration described in the text of the question exists and is correct;
- a line that is wrapped on the screen is one line;
- the code runs on Java 21 without preview features.

Do not forgive an error that is shown. If a fragment calls a method that throws a checked exception and neither catches nor declares it, the answer is "does not compile", however interesting the output would have been.

The mock exams here show whole classes more often than Oracle does, because each one is a file that the verifier runs. Where a question asks "Which lines compile?", the class shown contains all the lines, and you judge each line as if it stood there alone.

A way to read a question, in four passes:

1. **Does it compile?** Syntax, scope, access, definite assignment, checked exceptions, exhaustive switches. If one option says "does not compile", look for the reason first.
2. **Which types?** Overload chosen, conversions, generics, the target type of a lambda, the scope of a pattern variable.
3. **What runs?** Initialization order, control flow, changes to objects, exceptions, the closing of resources.
4. **What does the API promise?** The exact behaviour of the collection, stream, date, file or formatting method. Order that is not promised is not an answer.

## The Exams

| Exam | Questions | Answers |
| --- | --- | --- |
| Mock exam 1 | [exam-1.md](exam-1.md) | [exam-1-answers.md](exam-1-answers.md) |
| Mock exam 2 | [exam-2.md](exam-2.md) | [exam-2-answers.md](exam-2-answers.md) |
| Mock exam 3 | [exam-3.md](exam-3.md) | [exam-3-answers.md](exam-3-answers.md) |

The three exams are of equal difficulty and ask about different rules, so the order does not matter. Leave at least a few days between two exams, and use them for the drills below. Do not sit the same exam twice within a month; you would be testing your memory of the questions.

## After an Exam

Before you open the answers, write down:

```text
date:
time used:
question reached at the end of the time:
questions answered by guessing:
```

Then score it. One point for a question answered exactly as keyed; for "Choose two", both letters and no other.

| Points | Meaning |
| --- | --- |
| 42 or more | Ready. Book the exam while it is fresh. |
| 34 to 41 | A pass, with little to spare. Do the drills for your weak objectives, then sit the next mock exam. |
| 27 to 33 | Not yet. Find the two or three objectives where you lost most, and work through their units again, quiz included. |
| 26 or fewer | Go back to the units in order. The exam is testing rules you have not practised. |

For every question you missed or guessed, also when the guess was right:

1. Read the explanation of the option you chose, and of the right one.
2. Open the question's file and change it until it shows what you had expected. Seeing the compiler's message or the output teaches more than reading about it.
3. Follow the link to the unit, and repeat the questions of that unit's quiz on the same rule.
4. Write the rule in one sentence in your own words.

## Objective Drills

After scoring, count your points for each objective. The table says which questions belong to it, and which units to repeat when you lost more than a third of them.

| Objective | Units | Mock exam 1 | Mock exam 2 | Mock exam 3 |
| --- | --- | --- | --- | --- |
| Handling Date, Time, Text, Numeric and Boolean Values | 02 to 05, 31 | 2, 5, 32, 33, 39, 45 | 4, 10, 17, 18, 30, 31 | 8, 23, 24, 25, 33, 36 |
| Controlling Program Flow | 06, 07, 17 | 14, 19, 36, 46 | 12, 33, 39, 40 | 17, 22, 40, 44 |
| Using Object-Oriented Concepts in Java | 08 to 17 | 4, 6, 11, 13, 20, 22, 24, 29, 30, 43, 50 | 3, 7, 8, 20, 21, 23, 26, 28, 29, 32, 44 | 2, 7, 9, 10, 14, 19, 20, 37, 38, 45, 48 |
| Handling Exceptions | 18, 19 | 3, 15, 26, 49 | 13, 16, 43, 47 | 21, 34, 35, 47 |
| Working with Arrays and Collections | 20 to 25 | 12, 17, 35, 38, 48 | 2, 22, 24, 25, 34 | 5, 13, 16, 18, 41 |
| Working with Streams and Lambda Expressions | 26 to 30 | 9, 10, 28, 31, 34, 37, 42 | 1, 6, 27, 38, 45, 46, 48 | 1, 3, 6, 11, 15, 43, 50 |
| Packaging and Deploying Java Code | 38 to 40 | 1, 7, 27, 47 | 14, 19, 36, 42 | 12, 28, 31, 49 |
| Managing Concurrent Code Execution | 36, 37 | 18, 21, 40, 41 | 11, 15, 41, 49 | 26, 32, 39, 42 |
| Using Java I/O API | 33 to 35 | 8, 16, 44 | 9, 35, 50 | 27, 29, 30 |
| Implementing Localization | 32 | 23, 25 | 5, 37 | 4, 46 |

A drill for one objective: do the quiz of each of its units again, on paper, ten questions in 24 minutes. Then, for each trap of those units, cover the corrected version and say what is wrong before you look.

## What Next

[Unit 43](../43-ecommerce/unit-43.md) is the closing project of the course. It is not exam material.
